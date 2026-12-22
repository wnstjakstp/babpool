package com.ssafy.bappool.restaurant.dto;

import lombok.Data;
import java.util.List;

/** API-S01 검색 조건. Mapper XML 의 <if> 로 조건을 붙인다 */
@Data
public class RestaurantSearch {
    private Integer districtId;
    private Integer categoryId;
    private Integer priceLevel;
    private String q;
    private String sort = "score";      // score | reviews | latest
    private int page;
    private int size;
    private int offset;
    private List<String> keywords;      // q 를 공백으로 나눈 것 ("강남 초밥" → [강남, 초밥])
    private String badge;               // HONOR | RECOMMENDED (목록의 "POOL 명예만" 필터)
    private Long userId;                // 로그인 사용자 (비로그인이면 null) → 찜 여부 계산용
}
