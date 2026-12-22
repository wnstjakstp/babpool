package com.ssafy.bappool.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 밥풀 AI 서버(FastAPI, bappool-ai) 호출을 한 곳에 모은다.
 * GMS 키는 FastAPI 쪽 .env 에만 있고, 스프링은 키를 모른다. (브라우저 → 스프링 → FastAPI → GMS)
 *
 *  POST /ai/summary      후기 요약
 *  POST /ai/chat/parse   질문 → 검색 조건
 *  POST /ai/chat/answer  후보 → 순위 + 추천 답변
 *
 * FastAPI 가 꺼져 있거나 503 을 주면 AI_UNAVAILABLE("잠시 후 다시 시도해 주세요")로 바꾼다.
 */
@Slf4j
@Component
public class AiServerClient {
    private final RestClient client;

    public AiServerClient(@Value("${bappool.ai.server-url:http://localhost:8000}") String serverUrl,
                          @Value("${bappool.ai.timeout-seconds:30}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(timeoutSeconds * 1000);
        this.client = RestClient.builder().baseUrl(serverUrl).requestFactory(f).build();
    }

    public JsonNode post(String path, Object body) {
        try {
            return client.post().uri(path).contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(JsonNode.class);
        } catch (Exception e) {
            log.warn("AI server call failed: {} ({})", path, e.getMessage());
            throw new ApiException(ErrorCode.AI_UNAVAILABLE);
        }
    }
}
