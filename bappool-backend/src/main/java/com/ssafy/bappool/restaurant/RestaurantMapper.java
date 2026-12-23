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
    RestaurantDetail findDetail(@Param("restaurantId") Long restaurantId, @Param("userId") Long userId);
    boolean existsOpen(@Param("restaurantId") Long restaurantId);

    // ===== 찜 (김민서) =====
    int insertFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);   // S06
    int deleteFavorite(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);   // S07
    List<RestaurantCard> findFavorites(@Param("userId") Long userId);   // S08

    // ===== 지도 =====
    List<RestaurantCard> findInBounds(@Param("swLat") double swLat, @Param("swLng") double swLng,
                                      @Param("neLat") double neLat, @Param("neLng") double neLng,
                                      @Param("categoryId") Integer categoryId,
                                      @Param("userId") Long userId);   // S04
}