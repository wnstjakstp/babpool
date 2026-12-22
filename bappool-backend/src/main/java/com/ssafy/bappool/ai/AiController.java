package com.ssafy.bappool.ai;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AiController {
    private final SummaryService summaryService;

    /** API-AI01 AI 후기 요약 (없으면 404 NO_SUMMARY) */
    @GetMapping("/api/restaurants/{id}/summary")
    public Map<String, Object> summary(@PathVariable Long id) {
        return summaryService.get(id);
    }

    /**
     * API-AI02 챗봇 (4단계, 김민서, 선택). 구현 순서는 가이드 '4단계 RAG' 절 참고:
     * 0) 세션 준비·최근 6개  1) 조건 추출(LLM)  2) SQL 후보  3) 임베딩 유사도(LlmClient.cosine)
     * 4) 0.6×유사도 + 0.4×(R−1)/4  5) 답변 생성(LLM)  6) chat_messages 저장, 카드 숫자는 DB 값
     */
    @PostMapping("/api/chat")
    public Map<String, Object> chat(@RequestBody Map<String, Object> req,
                                    @LoginUser(required = false) SessionUser user) {
        throw new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }

    /** API-AI03 대화 기록 */
    @GetMapping("/api/chat/sessions/{sessionId}")
    public Map<String, Object> history(@PathVariable String sessionId) {
        throw new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }
}
