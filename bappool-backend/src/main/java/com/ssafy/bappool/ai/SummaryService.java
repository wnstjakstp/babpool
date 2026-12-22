package com.ssafy.bappool.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** F19 AI 후기 요약. 조회(AI01)·생성(ADM06)·04:00 배치. 요약 자체는 FastAPI(/ai/summary)가 만든다 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SummaryService {
    private static final int MIN_REVIEWS = 5;
    private final SummaryMapper summaryMapper;
    private final AiServerClient aiServer;

    /** API-AI01 */
    public Map<String, Object> get(Long restaurantId) {
        Map<String, Object> s = summaryMapper.findByRestaurant(restaurantId);
        if (s == null) throw new ApiException(ErrorCode.NO_SUMMARY);
        return s;
    }

    /** API-ADM06 / 배치: 상위 30개 후기로 요약을 만들어 덮어쓴다 */
    public void generate(Long restaurantId) {
        List<Map<String, Object>> reviews = summaryMapper.selectTopReviews(restaurantId, 30);
        if (reviews.size() < MIN_REVIEWS) throw new ApiException(ErrorCode.NO_SUMMARY);

        // FastAPI 로 보낼 모양: {restaurantName, reviews:[{trustLevel, rating, content}]}
        List<Map<String, Object>> payload = new ArrayList<>();
        long lastId = 0;
        for (Map<String, Object> r : reviews) {
            payload.add(Map.of("trustLevel", r.get("trustLevel"), "rating", r.get("rating"), "content", r.get("content")));
            lastId = Math.max(lastId, ((Number) r.get("reviewId")).longValue());
        }
        String name = summaryMapper.findRestaurantName(restaurantId);
        JsonNode out = aiServer.post("/ai/summary", Map.of("restaurantName", name == null ? "" : name, "reviews", payload));

        Map<String, Object> row = new HashMap<>();
        row.put("restaurantId", restaurantId);
        row.put("oneLine", out.path("oneLine").asText(""));
        row.put("pros", out.path("pros").toString());
        row.put("cons", out.path("cons").toString());
        row.put("menus", out.path("menus").toString());
        row.put("keywords", out.path("keywords").toString());
        row.put("basedReviewCount", reviews.size());
        row.put("lastReviewId", lastId);
        row.put("model", out.path("model").asText("unknown"));
        summaryMapper.upsert(row);
    }

    /** 매일 04:00 (평점 03:00 이후). 실패한 가게는 건너뛰고 다음 배치에서 다시 */
    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
    public void nightly() {
        for (Long id : summaryMapper.findDueRestaurantIds()) {
            try { generate(id); } catch (Exception e) { log.warn("summary failed: {}", id, e); }
        }
    }
}
