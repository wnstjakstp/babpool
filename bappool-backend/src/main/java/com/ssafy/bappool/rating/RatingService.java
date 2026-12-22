package com.ssafy.bappool.rating;

import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.rating.model.RatingResult;
import com.ssafy.bappool.rating.model.TrustInput;
import com.ssafy.bappool.rating.model.TrustResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 계산은 Calculator 에, DB 읽기·쓰기는 Mapper 에 맡기고 여기서는 순서만 잡는다 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingMapper ratingMapper;
    private final TrustScoreCalculator trustCalculator;
    private final WeightedRatingCalculator ratingCalculator;

    @Value("${bappool.rating.prior-mean:3.00}") private double priorMean;
    @Value("${bappool.rating.prior-weight:5}") private double priorWeight;

    /** 회원 1명의 신뢰도 T 를 다시 계산해 user_trust 에 저장 */
    @Transactional
    public TrustResult recalcUserTrust(Long userId) {
        TrustInput in = ratingMapper.selectTrustInput(userId);
        if (in == null) return null;
        TrustResult r = trustCalculator.calculate(in, LocalDateTime.now());
        ratingMapper.upsertTrust(userId, in, r.score(), r.level());
        return r;
    }

    /** 음식점 1곳의 점수 R 을 다시 계산해 restaurant_rating_stats 와 후기별 applied_weight 에 저장 */
    @Transactional
    public BigDecimal recalcRestaurant(Long restaurantId) {
        RatingResult r = ratingCalculator.calculate(ratingMapper.selectWeightInputs(restaurantId), LocalDate.now());
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("weightedScore", r.weightedScore());
        row.put("simpleAvg", r.simpleAvg());
        row.put("reviewCount", r.reviewCount());
        row.put("weightSum", r.weightSum());
        row.put("tasteAvg", r.tasteAvg());
        row.put("serviceAvg", r.serviceAvg());
        row.put("moodAvg", r.moodAvg());
        row.put("valueAvg", r.valueAvg());
        row.put("ratingHist", r.ratingHist());
        ratingMapper.upsertStats(restaurantId, row);
        ratingMapper.clearAppliedWeights(restaurantId);
        r.weights().forEach(ratingMapper::updateAppliedWeight);
        return r.weightedScore();
    }

    /** 전체 재계산 (03:00 배치, API-ADM05): 모든 회원 T → 모든 음식점 R 순서가 중요 */
    public void recalcAll() {
        long start = System.currentTimeMillis();
        List<Long> users = ratingMapper.selectActiveUserIds();
        users.forEach(this::recalcUserTrust);
        List<Long> restaurants = ratingMapper.selectRestaurantIds();
        restaurants.forEach(this::recalcRestaurant);
        log.info("recalcAll: users={}, restaurants={}, {}ms", users.size(), restaurants.size(), System.currentTimeMillis() - start);
    }

    /** API-S03 평점 근거 "왜 이 점수?" */
    public Map<String, Object> getRatingBasis(Long restaurantId) {
        Map<String, Object> stats = ratingMapper.selectStats(restaurantId);
        if (stats == null) throw new ApiException(ErrorCode.NOT_FOUND);
        BigDecimal score = (BigDecimal) stats.get("weightedScore");
        BigDecimal wSum = (BigDecimal) stats.get("weightSum");
        Map<String, Object> res = new LinkedHashMap<>(stats);
        res.put("badge", RatingBadge.of(score));
        res.put("collecting", RatingBadge.collecting(wSum));
        res.put("priorMean", priorMean);
        res.put("priorWeight", priorWeight);
        res.put("byLevel", ratingMapper.selectByLevel(restaurantId));
        res.put("topReviews", ratingMapper.selectTopWeighted(restaurantId, 5));
        res.put("formula", "w = (0.2 + 1.8×T/100) × 최근성,  R = (Σw·별점 + C·m) ÷ (Σw + C)");
        return res;
    }

    /** API-U09 내 신뢰도 상세 (지표별 0~1 값 포함) */
    public Map<String, Object> getMyTrust(Long userId) {
        Map<String, Object> stored = ratingMapper.selectTrust(userId);
        TrustInput in = ratingMapper.selectTrustInput(userId);
        if (stored == null || in == null) throw new ApiException(ErrorCode.NOT_FOUND);
        TrustResult r = trustCalculator.calculate(in, LocalDateTime.now());
        Map<String, Object> res = new LinkedHashMap<>(stored);
        res.put("factors", Map.of("activity", r.a(), "helpful", r.h(), "quality", r.q(),
                "tenure", r.d(), "distribution", r.s(), "penalty", r.p()));
        return res;
    }
}
