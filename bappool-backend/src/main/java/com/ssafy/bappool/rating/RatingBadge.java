package com.ssafy.bappool.rating;

import java.math.BigDecimal;

/** F18 점수 등급 배지. collecting(평가 수집 중)은 가중치 합 3 미만 */
public enum RatingBadge {
    HONOR, RECOMMENDED, NORMAL, BELOW;

    public static RatingBadge of(BigDecimal score) {
        if (score == null) return null;
        double s = score.doubleValue();
        if (s >= 4.00) return HONOR;
        if (s >= 3.50) return RECOMMENDED;
        if (s >= 3.00) return NORMAL;
        return BELOW;
    }

    public static boolean collecting(BigDecimal weightSum) {
        return weightSum == null || weightSum.doubleValue() < 3.0;
    }
}
