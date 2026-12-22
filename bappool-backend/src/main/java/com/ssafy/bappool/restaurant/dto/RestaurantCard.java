package com.ssafy.bappool.restaurant.dto;

import com.ssafy.bappool.rating.RatingBadge;
import lombok.Data;
import java.math.BigDecimal;

/** 목록 카드 한 장 (V03) */
@Data
public class RestaurantCard {
    private Long restaurantId;
    private String name;
    private String districtName;
    private String categoryName;
    private Integer priceLevel;
    private String thumbnailUrl;
    private BigDecimal lat;
    private BigDecimal lng;
    private BigDecimal weightedScore;
    private BigDecimal simpleAvg;
    private Integer reviewCount;
    private BigDecimal weightSum;
    private Boolean favorite;

    public RatingBadge getBadge() { return RatingBadge.of(weightedScore); }
    public boolean isCollecting() { return RatingBadge.collecting(weightSum); }
}
