package com.ssafy.bappool.ai;

import com.ssafy.bappool.restaurant.dto.RestaurantCard;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 챗봇 후보 가게: 목록 카드 + AI 요약 일부 (FastAPI 에 보낼 문단을 만드는 재료) */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatCandidate extends RestaurantCard {
    private String roadAddress;
    private String oneLine;   // restaurant_ai_summaries.one_line
    private String pros;      // JSON 문자열 ["...", "..."]
    private String keywords;

    /** FastAPI /ai/chat/answer 의 candidates[].doc. 임베딩 유사도와 LLM 근거가 이 글에서 나온다 */
    public String toDoc() {
        StringBuilder sb = new StringBuilder();
        sb.append(getName()).append(" · ").append(getDistrictName()).append(" · ").append(getCategoryName())
          .append(" · 가격대 ").append("₩".repeat(getPriceLevel() == null ? 1 : getPriceLevel())).append('\n');
        if (isCollecting()) sb.append("평가 수집 중\n");
        else if (getWeightedScore() != null) sb.append("밥풀 점수 ").append(getWeightedScore()).append(" (후기 ").append(getReviewCount()).append("개)\n");
        if (oneLine != null) sb.append("요약: ").append(oneLine).append('\n');
        if (pros != null) sb.append("좋은 점: ").append(pros).append('\n');
        if (keywords != null) sb.append("키워드: ").append(keywords);
        return sb.toString().trim();
    }
}
