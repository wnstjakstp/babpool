package com.ssafy.bappool.review.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** 후기 카드 (V04 목록, V08 내 후기) */
@Data
public class ReviewResponse {
    private Long reviewId;
    private Long restaurantId;
    private String restaurantName;
    private Long userId;
    private String nickname;        // 탈퇴 회원이면 '탈퇴한 사용자'
    private Integer trustLevel;     // 작성자 등급 배지 Lv1~5
    private BigDecimal rating;
    private BigDecimal taste;
    private BigDecimal service;
    private BigDecimal mood;
    private BigDecimal valueForMoney;
    private String content;
    private LocalDate visitDate;
    private Integer helpfulCount;
    private boolean helpedByMe;     // 로그인한 내가 도움돼요를 눌렀는지 (비로그인이면 false)
    private BigDecimal appliedWeight;
    private LocalDateTime createdAt;
    private String imageUrlsCsv;    // SQL GROUP_CONCAT 결과 (화면에는 imageUrls 로 나감)

    public List<String> getImageUrls() {
        return imageUrlsCsv == null || imageUrlsCsv.isBlank() ? List.of() : Arrays.asList(imageUrlsCsv.split(","));
    }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public String getImageUrlsCsv() { return imageUrlsCsv; }
}
