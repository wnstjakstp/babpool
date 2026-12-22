package com.ssafy.bappool.review;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** reviews 테이블 한 행 (T05) */
@Data
public class Review {
    private Long reviewId;
    private Long restaurantId;
    private Long userId;
    private BigDecimal rating;
    private BigDecimal taste;
    private BigDecimal service;
    private BigDecimal mood;
    private BigDecimal valueForMoney;
    private String content;
    private LocalDate visitDate;
    private Boolean isLatest;
    private String status;          // VISIBLE | HIDDEN | DELETED
    private Integer helpfulCount;
    private BigDecimal appliedWeight;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
