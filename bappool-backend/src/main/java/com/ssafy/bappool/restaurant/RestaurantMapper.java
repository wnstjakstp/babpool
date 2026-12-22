package com.ssafy.bappool.restaurant;

import com.ssafy.bappool.restaurant.dto.RestaurantCard;
import com.ssafy.bappool.restaurant.dto.RestaurantDetail;
import com.ssafy.bappool.restaurant.dto.RestaurantSearch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RestaurantMapper {
    List<RestaurantCard> search(RestaurantSearch cond);
    long count(RestaurantSearch cond);
    RestaurantDetail findDetail(@Param("restaurantId") Long restaurantId);
    boolean existsOpen(@Param("restaurantId") Long restaurantId);
}
