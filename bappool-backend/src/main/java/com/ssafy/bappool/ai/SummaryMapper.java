package com.ssafy.bappool.ai;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SummaryMapper {
    Map<String, Object> findByRestaurant(@Param("restaurantId") Long restaurantId);
    List<Map<String, Object>> selectTopReviews(@Param("restaurantId") Long restaurantId, @Param("limit") int limit);
    int upsert(Map<String, Object> row);
    List<Long> findDueRestaurantIds();

    @org.apache.ibatis.annotations.Select("SELECT name FROM restaurants WHERE restaurant_id = #{restaurantId}")
    String findRestaurantName(@Param("restaurantId") Long restaurantId);
}
