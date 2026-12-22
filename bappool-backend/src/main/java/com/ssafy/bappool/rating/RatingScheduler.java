package com.ssafy.bappool.rating;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 매일 03:00 전체 신뢰도·평점 재계산. AI 요약(04:00)보다 먼저 돌아야 applied_weight 가 최신이다 */
@Component
@RequiredArgsConstructor
public class RatingScheduler {
    private final RatingService ratingService;

    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Seoul")
    public void nightly() {
        ratingService.recalcAll();
    }
}
