package com.ssafy.bappool.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 시연 준비용: AI_SUMMARY_ON_STARTUP=true 로 켜면 서버가 뜰 때 요약이 필요한 가게를 한 번에 만든다.
 * (평소에는 매일 04:00 배치가 한다.) 점수 계산(RatingInitRunner) 뒤에 돌도록 순서를 늦게 둔다.
 * FastAPI(8000)가 먼저 켜져 있어야 한다. 별도 스레드라 서버 시작을 막지 않는다.
 */
@Slf4j
@Component
@Order(100)
@RequiredArgsConstructor
public class SummaryInitRunner implements ApplicationRunner {
    private final SummaryService summaryService;

    @Value("${bappool.ai.summary-on-startup:false}")
    private boolean enabled;

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        new Thread(() -> {
            log.info("AI 요약 일괄 생성 시작");
            summaryService.nightly();
            log.info("AI 요약 일괄 생성 끝");
        }, "summary-init").start();
    }
}
