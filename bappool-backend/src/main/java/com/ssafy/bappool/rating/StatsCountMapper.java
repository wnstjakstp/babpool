package com.ssafy.bappool.rating;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StatsCountMapper {
    @Select("SELECT COUNT(*) FROM restaurant_rating_stats")
    long count();
}
