package com.ssafy.bappool.review;

import com.ssafy.bappool.review.dto.ReviewResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReviewMapper {
    int insert(Review review);
    int clearLatest(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);
    int restoreLatest(@Param("userId") Long userId, @Param("restaurantId") Long restaurantId);
    int insertImages(@Param("reviewId") Long reviewId, @Param("urls") List<String> urls);
    int deleteImages(@Param("reviewId") Long reviewId);
    Review findById(@Param("reviewId") Long reviewId);
    ReviewResponse findResponseById(@Param("reviewId") Long reviewId);
    List<ReviewResponse> findByRestaurant(@Param("restaurantId") Long restaurantId, @Param("sort") String sort,
                                          @Param("size") int size, @Param("offset") int offset);
    long countByRestaurant(@Param("restaurantId") Long restaurantId);
    List<ReviewResponse> findByUser(@Param("userId") Long userId, @Param("size") int size, @Param("offset") int offset);
    long countByUser(@Param("userId") Long userId);
    int update(Review review);
    int updateStatus(@Param("reviewId") Long reviewId, @Param("status") String status);
    int changeHelpfulCount(@Param("reviewId") Long reviewId, @Param("delta") int delta);
    int insertHelpful(@Param("reviewId") Long reviewId, @Param("userId") Long userId);
    int deleteHelpful(@Param("reviewId") Long reviewId, @Param("userId") Long userId);
    List<Long> findHelpedReviewIds(@Param("userId") Long userId, @Param("reviewIds") List<Long> reviewIds);
    int insertReport(@Param("reviewId") Long reviewId, @Param("reporterId") Long reporterId,
                     @Param("reason") String reason, @Param("detail") String detail);
    int countReporters(@Param("reviewId") Long reviewId);
}
