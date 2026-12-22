package com.ssafy.bappool.admin;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdminMapper {
    @Select("""
            SELECT rr.report_id AS reportId, rr.review_id AS reviewId, rs.name AS restaurantName,
                   LEFT(rv.content, 80) AS excerpt, u.nickname AS authorNickname, rr.reason, rr.detail,
                   rr.status, rv.status AS reviewStatus, rr.created_at AS createdAt,
                   (SELECT COUNT(*) FROM review_reports x WHERE x.review_id = rr.review_id) AS reportCount
            FROM review_reports rr
            JOIN reviews rv ON rv.review_id = rr.review_id
            JOIN restaurants rs ON rs.restaurant_id = rv.restaurant_id
            JOIN users u ON u.user_id = rv.user_id
            WHERE rr.status = #{status}
            ORDER BY rr.created_at DESC
            """)
    List<Map<String, Object>> findReports(@Param("status") String status);

    @Select("""
            SELECT rr.review_id AS reviewId, rv.user_id AS authorId, rv.restaurant_id AS restaurantId
            FROM review_reports rr JOIN reviews rv ON rv.review_id = rr.review_id
            WHERE rr.report_id = #{reportId}
            """)
    Map<String, Object> findReportTarget(@Param("reportId") Long reportId);

    /** 같은 후기에 걸린 신고를 한꺼번에 같은 결과로 처리 */
    @Update("UPDATE review_reports SET status = #{status} WHERE review_id = #{reviewId} AND status = 'PENDING'")
    int resolveReports(@Param("reviewId") Long reviewId, @Param("status") String status);
}
