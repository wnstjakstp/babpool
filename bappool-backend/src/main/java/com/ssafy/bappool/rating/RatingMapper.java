package com.ssafy.bappool.rating;

import com.ssafy.bappool.rating.model.TrustInput;
import com.ssafy.bappool.rating.model.WeightedReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface RatingMapper {
    // ---- 신뢰도 ----
    TrustInput selectTrustInput(@Param("userId") Long userId);
    int upsertTrust(@Param("userId") Long userId, @Param("in") TrustInput in,
                    @Param("score") BigDecimal score, @Param("level") int level);
    List<Long> selectActiveUserIds();
    Map<String, Object> selectTrust(@Param("userId") Long userId);

    // ---- 음식점 점수 ----
    List<WeightedReview> selectWeightInputs(@Param("restaurantId") Long restaurantId);
    /** r 은 RatingService 가 만든 Map (record 대신 Map 을 넘기면 MyBatis 버전과 상관없이 안전) */
    int upsertStats(@Param("restaurantId") Long restaurantId, @Param("r") Map<String, Object> r);
    int clearAppliedWeights(@Param("restaurantId") Long restaurantId);
    int updateAppliedWeight(@Param("reviewId") Long reviewId, @Param("w") BigDecimal w);
    List<Long> selectRestaurantIds();

    // ---- 평점 근거 (S03) ----
    Map<String, Object> selectStats(@Param("restaurantId") Long restaurantId);
    List<Map<String, Object>> selectByLevel(@Param("restaurantId") Long restaurantId);
    List<Map<String, Object>> selectTopWeighted(@Param("restaurantId") Long restaurantId, @Param("limit") int limit);
}
