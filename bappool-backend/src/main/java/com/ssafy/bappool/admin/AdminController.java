package com.ssafy.bappool.admin;

import com.ssafy.bappool.ai.SummaryService;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.rating.RatingService;
import com.ssafy.bappool.review.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** /api/admin/** 는 AdminInterceptor 가 role=ADMIN 만 통과시킨다. 관리자도 점수를 직접 고칠 수는 없다 (N10) */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminMapper adminMapper;
    private final ReviewMapper reviewMapper;
    private final RatingService ratingService;
    private final SummaryService summaryService;

    /** API-ADM01 음식점 등록 (TODO 민서: restaurants INSERT + restaurant_rating_stats 빈 행) */
    @PostMapping("/restaurants")
    public void createRestaurant(@RequestBody Map<String, Object> req) {
        throw new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }

    /** API-ADM02 음식점 수정·폐업 (TODO 민서) */
    @PutMapping("/restaurants/{id}")
    public void updateRestaurant(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        throw new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }

    /** API-ADM03 신고 목록 */
    @GetMapping("/reports")
    public List<Map<String, Object>> reports(@RequestParam(defaultValue = "PENDING") String status) {
        return adminMapper.findReports(status);
    }

    /** API-ADM04 신고 처리: ACCEPTED = 숨김 확정(작성자 P 증가), REJECTED = 복구 */
    @PatchMapping("/reports/{reportId}")
    @Transactional
    public void handleReport(@PathVariable Long reportId, @RequestBody Map<String, String> req) {
        String status = req.get("status");
        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) throw new ApiException(ErrorCode.VALIDATION_ERROR);
        Map<String, Object> t = adminMapper.findReportTarget(reportId);
        if (t == null) throw new ApiException(ErrorCode.NOT_FOUND);
        Long reviewId = ((Number) t.get("reviewId")).longValue();
        adminMapper.resolveReports(reviewId, status);
        reviewMapper.updateStatus(reviewId, "ACCEPTED".equals(status) ? "HIDDEN" : "VISIBLE");
        ratingService.recalcUserTrust(((Number) t.get("authorId")).longValue());
        ratingService.recalcRestaurant(((Number) t.get("restaurantId")).longValue());
    }

    /** API-ADM05 전체 재계산 */
    @PostMapping("/ratings/recalculate")
    public Map<String, String> recalculate() {
        ratingService.recalcAll();
        return Map.of("result", "OK");
    }

    /** API-ADM06 AI 요약 즉시 재생성 */
    @PostMapping("/ai/summaries/{id}")
    public Map<String, Object> regenerateSummary(@PathVariable Long id) {
        summaryService.generate(id);
        return summaryService.get(id);
    }
}
