package com.ssafy.bappool.rating.model;

import java.math.BigDecimal;
import java.util.Map;

/** 음식점 점수 계산 결과 → restaurant_rating_stats 한 행 + 후기별 applied_weight */
public record RatingResult(BigDecimal weightedScore, BigDecimal simpleAvg, int reviewCount, BigDecimal weightSum,
                           BigDecimal tasteAvg, BigDecimal serviceAvg, BigDecimal moodAvg, BigDecimal valueAvg,
                           String ratingHist, Map<Long, BigDecimal> weights) {}
