package com.ssafy.bappool.ai;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ChatMapper {
    /** 조건에 맞는 후보 (값이 null 인 조건은 빠진다). 점수 높은 순 limit 개 */
    List<ChatCandidate> findCandidates(@Param("districtId") Integer districtId,
                                       @Param("categoryId") Integer categoryId,
                                       @Param("maxPrice") Integer maxPrice,
                                       @Param("limit") int limit);

    /** 세션 주인 확인용. 없으면 null, 비회원 세션이면 {userId: null} */
    Map<String, Object> findSession(@Param("sessionId") String sessionId);
    int insertSession(@Param("sessionId") String sessionId, @Param("userId") Long userId);

    int insertMessage(@Param("sessionId") String sessionId, @Param("role") String role,
                      @Param("content") String content, @Param("citedIds") String citedIds);

    /** 최근 n 개를 시간 순서대로 (LLM 에 앞 대화로 넘김) */
    List<Map<String, Object>> findRecentMessages(@Param("sessionId") String sessionId, @Param("limit") int limit);
    List<Map<String, Object>> findMessages(@Param("sessionId") String sessionId);

    /** 기록 화면에서 추천 카드를 다시 그릴 때 */
    List<ChatCandidate> findCardsByIds(@Param("ids") List<Long> ids);
}
