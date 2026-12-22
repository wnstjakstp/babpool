package com.ssafy.bappool.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * SSAFY GMS (OpenAI 호환) 호출을 한 곳에 모은다. 키는 환경변수 GMS_KEY 로만 (N02).
 *  - chatJson : /chat/completions, JSON 응답 모드 → JsonNode
 *  - embed    : /embeddings → float[] (1536차원)
 */
@Slf4j
@Component
public class LlmClient {
    private final RestClient client;
    private final ObjectMapper om = new ObjectMapper();
    private final String chatModel;
    private final String embeddingModel;

    public LlmClient(@Value("${bappool.ai.base-url}") String baseUrl,
                     @Value("${bappool.ai.api-key:}") String apiKey,
                     @Value("${bappool.ai.chat-model}") String chatModel,
                     @Value("${bappool.ai.embedding-model}") String embeddingModel,
                     @Value("${bappool.ai.timeout-seconds:20}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(timeoutSeconds * 1000);
        f.setReadTimeout(timeoutSeconds * 1000);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(f)
                .defaultHeader("Authorization", "Bearer " + apiKey).build();
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    /** system + user 메시지를 보내고, 모델이 돌려준 JSON 문자열을 JsonNode 로 */
    public JsonNode chatJson(String systemPrompt, String userContent) {
        Map<String, Object> body = Map.of(
                "model", chatModel,
                "temperature", 0.2,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userContent)));
        try {
            JsonNode res = client.post().uri("/chat/completions").contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(JsonNode.class);
            String content = res.path("choices").path(0).path("message").path("content").asText();
            return om.readTree(content);
        } catch (Exception e) {
            log.warn("LLM call failed", e);
            throw new ApiException(ErrorCode.AI_UNAVAILABLE);
        }
    }

    public float[] embed(String text) {
        try {
            JsonNode res = client.post().uri("/embeddings").contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model", embeddingModel, "input", text)).retrieve().body(JsonNode.class);
            JsonNode arr = res.path("data").path(0).path("embedding");
            float[] v = new float[arr.size()];
            for (int i = 0; i < v.length; i++) v[i] = (float) arr.get(i).asDouble();
            return v;
        } catch (Exception e) {
            log.warn("embedding failed", e);
            throw new ApiException(ErrorCode.AI_UNAVAILABLE);
        }
    }

    /** RAG 의미 검색용 코사인 유사도 */
    public static double cosine(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) { dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i]; }
        return na == 0 || nb == 0 ? 0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    public String getChatModel() { return chatModel; }
}
