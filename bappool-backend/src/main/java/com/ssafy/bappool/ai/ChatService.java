package com.ssafy.bappool.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.meta.MetaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * F20 RAG 맛집 챗봇. DB 는 스프링만 만지고, LLM 이 필요한 두 단계만 FastAPI 에 맡긴다.
 *
 *  0) 세션 준비 + 최근 대화 6개
 *  1) FastAPI /ai/chat/parse  : 질문 → {district, category, maxPrice}
 *  2) SQL 후보 40곳 (없으면 카테고리 → 가격 → 구 순서로 조건을 풀어 다시)
 *  3) FastAPI /ai/chat/answer : 0.6×유사도 + 0.4×(R−1)/4 상위 5곳 → 추천 최대 3곳 + 이유
 *  4) 추천 id 가 후보 안에 있는지 다시 확인, 점수·가격은 DB 값(카드)으로 채움 (N12)
 *  5) chat_messages 에 질문·답변 저장
 */
@Service
@RequiredArgsConstructor
public class ChatService {
    private static final int HISTORY = 6;
    private static final int CANDIDATES = 40;

    private final ChatMapper chatMapper;
    private final MetaMapper metaMapper;
    private final AiServerClient aiServer;
    private final ObjectMapper om = new ObjectMapper();

    @Transactional
    public Map<String, Object> chat(String sessionId, String message, SessionUser user) {
        if (message == null || message.isBlank() || message.length() > 500) throw new ApiException(ErrorCode.VALIDATION_ERROR);
        Long userId = user == null ? null : user.userId();

        // 0) 세션
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
            chatMapper.insertSession(sessionId, userId);
        } else {
            checkOwner(sessionId, userId);
        }
        List<Map<String, Object>> history = chatMapper.findRecentMessages(sessionId, HISTORY);

        // 1) 조건 추출 — 구·카테고리 이름은 DB 목록 안에서만 고르게 한다
        Map<String, Integer> districts = metaMapper.findDistricts().stream()
                .collect(Collectors.toMap(MetaMapper.DistrictRow::getName, MetaMapper.DistrictRow::getDistrictId, (a, b) -> a, LinkedHashMap::new));
        Map<String, Integer> categories = metaMapper.findCategories().stream()
                .collect(Collectors.toMap(MetaMapper.CategoryRow::getName, MetaMapper.CategoryRow::getCategoryId, (a, b) -> a, LinkedHashMap::new));
        JsonNode parsed = aiServer.post("/ai/chat/parse", Map.of(
                "message", message, "history", history,
                "districts", districts.keySet(), "categories", categories.keySet()));
        Integer districtId = districts.get(parsed.path("district").asText(null));
        Integer categoryId = categories.get(parsed.path("category").asText(null));
        Integer maxPrice = parsed.path("maxPrice").isInt() ? parsed.path("maxPrice").asInt() : null;

        // 2) SQL 후보. 너무 좁으면 조건을 하나씩 푼다
        //    실제로 쓴 조건(used*)을 따로 기억해 두고, 화면의 "찾은 조건"에는 그것만 보여 준다
        Integer usedDistrict = districtId, usedCategory = categoryId, usedMax = maxPrice;
        List<ChatCandidate> cands = chatMapper.findCandidates(districtId, categoryId, maxPrice, CANDIDATES);
        if (cands.isEmpty() && categoryId != null) {
            usedCategory = null;
            cands = chatMapper.findCandidates(districtId, null, maxPrice, CANDIDATES);
        }
        if (cands.isEmpty() && maxPrice != null) {
            usedCategory = null; usedMax = null;
            cands = chatMapper.findCandidates(districtId, null, null, CANDIDATES);
        }
        if (cands.isEmpty()) {
            usedDistrict = null; usedCategory = null; usedMax = null;
            cands = chatMapper.findCandidates(null, null, null, CANDIDATES);
        }
        boolean relaxed = !java.util.Objects.equals(usedDistrict, districtId)
                || !java.util.Objects.equals(usedCategory, categoryId)
                || !java.util.Objects.equals(usedMax, maxPrice);
        Map<Long, ChatCandidate> byId = cands.stream()
                .collect(Collectors.toMap(ChatCandidate::getRestaurantId, c -> c, (a, b) -> a, LinkedHashMap::new));

        // 3) 순위 + 답변
        List<Map<String, Object>> docs = cands.stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("restaurantId", c.getRestaurantId());
            m.put("doc", c.toDoc());
            m.put("score", c.getWeightedScore());
            m.put("collecting", c.isCollecting());
            return m;
        }).toList();
        JsonNode ans = aiServer.post("/ai/chat/answer", Map.of("message", message, "history", history, "candidates", docs));

        // 4) 검증 + DB 값으로 카드 채우기
        List<Map<String, Object>> recs = new ArrayList<>();
        for (JsonNode r : ans.path("recommendations")) {
            ChatCandidate c = byId.get(r.path("restaurantId").asLong());
            if (c == null) continue; // 후보에 없는 가게는 버린다 (환각 방지)
            Map<String, Object> card = om.convertValue(c, Map.class);
            card.keySet().removeAll(List.of("oneLine", "pros", "keywords", "roadAddress"));
            card.put("reason", r.path("reason").asText(""));
            recs.add(card);
            if (recs.size() == 3) break;
        }
        String answer = ans.path("answer").asText("추천을 만들지 못했어요.");

        // 5) 저장
        chatMapper.insertMessage(sessionId, "USER", message, null);
        chatMapper.insertMessage(sessionId, "ASSISTANT", answer,
                recs.stream().map(m -> String.valueOf(m.get("restaurantId"))).collect(Collectors.joining(",")));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("sessionId", sessionId);
        res.put("answer", answer);
        res.put("recommendations", recs);
        res.put("conditions", Map.of(
                "district", usedDistrict == null ? "" : nullable(parsed.path("district")),
                "category", usedCategory == null ? "" : nullable(parsed.path("category")),
                "maxPrice", usedMax == null ? "" : usedMax));
        res.put("relaxed", relaxed);   // true = 조건에 맞는 가게가 없어 조건을 넓혀서 찾았음
        return res;
    }

    /** API-AI03 대화 기록: 추천 카드도 DB 값으로 다시 채워서 */
    public Map<String, Object> history(String sessionId, SessionUser user) {
        checkOwner(sessionId, user == null ? null : user.userId());
        List<Map<String, Object>> msgs = chatMapper.findMessages(sessionId);
        for (Map<String, Object> m : msgs) {
            String ids = (String) m.remove("citedRestaurantIds");
            List<Long> idList = ids == null || ids.isBlank() ? List.of()
                    : Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
            m.put("recommendations", idList.isEmpty() ? List.of() : chatMapper.findCardsByIds(idList));
        }
        return Map.of("sessionId", sessionId, "messages", msgs);
    }

    /** 다른 회원의 대화방은 못 본다. 비회원 대화방은 sessionId(UUID)를 아는 사람만 */
    private void checkOwner(String sessionId, Long userId) {
        Map<String, Object> s = chatMapper.findSession(sessionId);
        if (s == null) throw new ApiException(ErrorCode.NOT_FOUND);
        Object owner = s.get("userId");
        if (owner != null && (userId == null || ((Number) owner).longValue() != userId)) throw new ApiException(ErrorCode.FORBIDDEN);
    }

    private static Object nullable(JsonNode n) { return n.isNull() || n.isMissingNode() ? "" : n.asText(); }
}
