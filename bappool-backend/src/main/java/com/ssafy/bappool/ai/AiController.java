package com.ssafy.bappool.ai;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AiController {
    private final SummaryService summaryService;
    private final ChatService chatService;

    /** API-AI01 AI 후기 요약 (없으면 404 NO_SUMMARY) */
    @GetMapping("/api/restaurants/{id}/summary")
    public Map<String, Object> summary(@PathVariable Long id) {
        return summaryService.get(id);
    }

    /** API-AI02 챗봇. body: {sessionId?(첫 질문이면 비움), message}. 비회원도 쓸 수 있다 */
    @PostMapping("/api/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> req,
                                    @LoginUser(required = false) SessionUser user) {
        return chatService.chat(req.get("sessionId"), req.get("message"), user);
    }

    /** API-AI03 대화 기록 */
    @GetMapping("/api/chat/sessions/{sessionId}")
    public Map<String, Object> history(@PathVariable String sessionId,
                                       @LoginUser(required = false) SessionUser user) {
        return chatService.history(sessionId, user);
    }
}
