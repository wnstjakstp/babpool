package com.ssafy.bappool.rating.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 음식점 점수 계산 대상 후기 1개 (status=VISIBLE, is_latest=1, 탈퇴 안 한 작성자) */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeightedReview {
    private Long reviewId;
    private BigDecimal rating;
    private BigDecimal taste;
    private BigDecimal service;
    private BigDecimal mood;
    private BigDecimal valueForMoney;
    private LocalDate visitDate;
    private BigDecimal trustScore;     // 작성자 신뢰도 T (0~100)

    public static WeightedReview of(long id, double rating, double trust, LocalDate visit) {
        return new WeightedReview(id, BigDecimal.valueOf(rating), null, null, null, null, visit, BigDecimal.valueOf(trust));
    }
}
