package com.ssafy.bappool.review.dto;

import java.math.BigDecimal;

/** replacedPrevious=true : 이전 후기는 남지만 점수에서는 이번 후기가 대신한다 */
public record ReviewCreateResponse(Long reviewId, boolean replacedPrevious, BigDecimal newWeightedScore) {}
