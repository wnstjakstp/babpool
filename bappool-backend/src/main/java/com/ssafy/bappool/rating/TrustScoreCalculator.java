package com.ssafy.bappool.rating;

import com.ssafy.bappool.rating.model.TrustInput;
import com.ssafy.bappool.rating.model.TrustResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 리뷰어 신뢰도 T (명세서 2-2). DB 를 모르는 순수 계산 클래스라 JUnit 으로 바로 검증한다.
 *
 *   T = 100 × (0.30·A + 0.25·H + 0.15·Q + 0.10·D + 0.20·S) × (1 − P)
 *
 *   A 활동량       = min(1, ln(1+n) / ln(51))
 *   H 받은 공감     = h / (h + 10)
 *   Q 성실도       = 0.5 × min(1, 평균 길이/300) + 0.5 × 사진 비율
 *   D 가입 기간     = min(1, 가입 일수 / 180)
 *   S 분포 건전성   = 후기 3개 미만 0.5, 아니면 min(1, 표준편차/0.8); 극단 별점 80% 이상이면 × 0.5
 *   P 신고 감점     = min(0.5, 0.1 × 숨김 확정 후기 수)
 */
@Component
public class TrustScoreCalculator {

    public TrustResult calculate(TrustInput in, LocalDateTime now) {
        int n = in.getReviewCount();
        double a = Math.min(1.0, Math.log(1 + n) / Math.log(51));
        double h = in.getHelpfulWeight() / (in.getHelpfulWeight() + 10.0);
        double q = 0.5 * Math.min(1.0, in.getAvgContentLength() / 300.0) + 0.5 * clamp01(in.getPhotoRatio());
        long days = in.getJoinedAt() == null ? 0 : Math.max(0, Duration.between(in.getJoinedAt(), now).toDays());
        double d = Math.min(1.0, days / 180.0);
        double s = n < 3 ? 0.5 : Math.min(1.0, in.getRatingStddev() / 0.8);
        if (n >= 3 && in.getExtremeRatio() >= 0.8) s *= 0.5;
        double p = Math.min(0.5, 0.1 * in.getHiddenReviewCount());

        double t = 100.0 * (0.30 * a + 0.25 * h + 0.15 * q + 0.10 * d + 0.20 * s) * (1 - p);
        BigDecimal score = BigDecimal.valueOf(t).setScale(2, RoundingMode.HALF_UP);
        return new TrustResult(score, level(score.doubleValue()), a, h, q, d, s, p);
    }

    /** Lv1 새싹 ~ Lv5 밥풀 마스터 (20점 간격) */
    public int level(double score) {
        if (score >= 80) return 5;
        if (score >= 60) return 4;
        if (score >= 40) return 3;
        if (score >= 20) return 2;
        return 1;
    }

    private static double clamp01(double v) { return Math.max(0, Math.min(1, v)); }
}
