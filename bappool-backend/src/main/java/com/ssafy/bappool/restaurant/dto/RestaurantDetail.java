package com.ssafy.bappool.restaurant.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/** 상세 (V04) = 카드 + 주소·연락처·세부 평균·별점 분포 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RestaurantDetail extends RestaurantCard {
    private Integer districtId;
    private Integer categoryId;
    private String roadAddress;
    private String phone;
    private String openingHours;
    private String status;
    private BigDecimal tasteAvg;
    private BigDecimal serviceAvg;
    private BigDecimal moodAvg;
    private BigDecimal valueAvg;
    private String ratingHist;      // {"1":0,"2":1,"3":3,"4":8,"5":15}
    private Boolean favorited;      // 로그인 사용자가 찜했는지 (TODO 민서: S06~S08)
}
