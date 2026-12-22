package com.ssafy.bappool.review;

import com.ssafy.bappool.common.dto.PageResponse;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.rating.RatingService;
import com.ssafy.bappool.restaurant.RestaurantMapper;
import com.ssafy.bappool.review.dto.ReportRequest;
import com.ssafy.bappool.review.dto.ReviewCreateResponse;
import com.ssafy.bappool.review.dto.ReviewRequest;
import com.ssafy.bappool.review.dto.ReviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    /** 신고가 이만큼 모이면 자동 숨김 (F12) */
    private static final int AUTO_HIDE_REPORTS = 3;

    private final ReviewMapper reviewMapper;
    private final RestaurantMapper restaurantMapper;
    private final RatingService ratingService;

    // ===================== 조회 =====================

    /** API-R01 음식점 후기 목록 (sort = trust | latest | rating) */
    public PageResponse<ReviewResponse> listByRestaurant(Long restaurantId, String sort, Integer page, Integer size, Long userId) {
        int p = PageResponse.clampPage(page), s = PageResponse.clampSize(size);
        List<ReviewResponse> list = reviewMapper.findByRestaurant(restaurantId, sort, s, p * s);
        // 로그인했으면 이 페이지 후기 중 내가 도움돼요 누른 것만 한 번에 조회해서 표시
        if (userId != null && !list.isEmpty()) {
            List<Long> ids = list.stream().map(ReviewResponse::getReviewId).toList();
            java.util.Set<Long> helped = new java.util.HashSet<>(reviewMapper.findHelpedReviewIds(userId, ids));
            list.forEach(r -> r.setHelpedByMe(helped.contains(r.getReviewId())));
        }
        return PageResponse.of(list, p, s, reviewMapper.countByRestaurant(restaurantId));
    }

    /** API-U08 회원이 쓴 후기 */
    public PageResponse<ReviewResponse> listByUser(Long userId, Integer page, Integer size) {
        int p = PageResponse.clampPage(page), s = PageResponse.clampSize(size);
        return PageResponse.of(reviewMapper.findByUser(userId, s, p * s), p, s, reviewMapper.countByUser(userId));
    }

    /** API-R03 */
    public ReviewResponse get(Long reviewId) {
        ReviewResponse r = reviewMapper.findResponseById(reviewId);
        if (r == null) throw new ApiException(ErrorCode.NOT_FOUND);
        return r;
    }

    // ===================== 작성·수정·삭제 =====================

    /**
     * API-R02 후기 작성. 아래 전부가 한 트랜잭션이다 (중간에 실패하면 모두 되돌림).
     * 1) 이전 후기 is_latest=0  2) 후기 저장  3) 사진 저장  4) 음식점 점수 재계산
     */
    @Transactional
    public ReviewCreateResponse create(Long userId, Long restaurantId, ReviewRequest req) {
        if (!restaurantMapper.existsOpen(restaurantId)) throw new ApiException(ErrorCode.NOT_FOUND);
        validateHalfStep(req);

        boolean replaced = reviewMapper.clearLatest(userId, restaurantId) > 0;

        Review r = toReview(req);
        r.setUserId(userId);
        r.setRestaurantId(restaurantId);
        reviewMapper.insert(r);
        saveImages(r.getReviewId(), req.imageUrls());

        BigDecimal newScore = ratingService.recalcRestaurant(restaurantId);
        return new ReviewCreateResponse(r.getReviewId(), replaced, newScore);
    }

    /** API-R04 수정 (본인만) */
    @Transactional
    public ReviewResponse update(Long userId, Long reviewId, ReviewRequest req) {
        Review old = findMineVisible(userId, reviewId);
        validateHalfStep(req);
        Review r = toReview(req);
        r.setReviewId(reviewId);
        reviewMapper.update(r);
        reviewMapper.deleteImages(reviewId);              // 사진은 통째로 갈아끼운다
        saveImages(reviewId, req.imageUrls());
        ratingService.recalcRestaurant(old.getRestaurantId());
        return get(reviewId);
    }

    /** API-R05 삭제 (본인만, 소프트 삭제) */
    @Transactional
    public void delete(Long userId, Long reviewId) {
        Review old = findMineVisible(userId, reviewId);
        reviewMapper.updateStatus(reviewId, "DELETED");   // is_latest 도 0 이 된다
        if (Boolean.TRUE.equals(old.getIsLatest())) {
            reviewMapper.restoreLatest(userId, old.getRestaurantId());  // 앞 후기를 다시 대표로
        }
        ratingService.recalcRestaurant(old.getRestaurantId());
        ratingService.recalcUserTrust(userId);
    }

    // ===================== 도움돼요·신고 =====================

    /** API-R06 도움돼요 → 작성자 신뢰도(H) 재계산 */
    @Transactional
    public void addHelpful(Long userId, Long reviewId) {
        Review r = findVisible(reviewId);
        if (r.getUserId().equals(userId)) throw new ApiException(ErrorCode.SELF_HELPFUL);
        try {
            reviewMapper.insertHelpful(reviewId, userId);   // 복합 PK 가 중복을 막는다
        } catch (DuplicateKeyException e) {
            throw new ApiException(ErrorCode.ALREADY_HELPFUL);
        }
        reviewMapper.changeHelpfulCount(reviewId, 1);
        ratingService.recalcUserTrust(r.getUserId());
    }

    /** API-R07 도움돼요 취소 */
    @Transactional
    public void removeHelpful(Long userId, Long reviewId) {
        Review r = findVisible(reviewId);
        if (reviewMapper.deleteHelpful(reviewId, userId) > 0) {
            reviewMapper.changeHelpfulCount(reviewId, -1);
            ratingService.recalcUserTrust(r.getUserId());
        }
    }

    /** API-R08 신고. 서로 다른 회원 3명이면 자동 숨김 → 점수 재계산 */
    @Transactional
    public void report(Long userId, Long reviewId, ReportRequest req) {
        Review r = findVisible(reviewId);
        try {
            reviewMapper.insertReport(reviewId, userId, req.reason(), req.detail());
        } catch (DuplicateKeyException e) {
            throw new ApiException(ErrorCode.ALREADY_REPORTED);
        }
        if (reviewMapper.countReporters(reviewId) >= AUTO_HIDE_REPORTS) {
            reviewMapper.updateStatus(reviewId, "HIDDEN");
            ratingService.recalcRestaurant(r.getRestaurantId());
        }
    }

    // ===================== 내부 도우미 =====================

    private Review findVisible(Long reviewId) {
        Review r = reviewMapper.findById(reviewId);
        if (r == null || !"VISIBLE".equals(r.getStatus())) throw new ApiException(ErrorCode.NOT_FOUND);
        return r;
    }

    private Review findMineVisible(Long userId, Long reviewId) {
        Review r = findVisible(reviewId);
        if (!r.getUserId().equals(userId)) throw new ApiException(ErrorCode.FORBIDDEN);
        return r;
    }

    private void saveImages(Long reviewId, List<String> urls) {
        if (urls != null && !urls.isEmpty()) reviewMapper.insertImages(reviewId, urls);
    }

    /** 별점은 0.5 단위만 (4.3 같은 값 거절) */
    private void validateHalfStep(ReviewRequest req) {
        for (BigDecimal v : new BigDecimal[]{req.rating(), req.taste(), req.service(), req.mood(), req.valueForMoney()}) {
            if (v != null && v.multiply(BigDecimal.valueOf(2)).stripTrailingZeros().scale() > 0) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "별점은 0.5 단위로 입력해 주세요");
            }
        }
    }

    private Review toReview(ReviewRequest req) {
        Review r = new Review();
        r.setRating(req.rating());
        r.setTaste(req.taste());
        r.setService(req.service());
        r.setMood(req.mood());
        r.setValueForMoney(req.valueForMoney());
        r.setContent(req.content());
        r.setVisitDate(req.visitDate());
        return r;
    }
}
