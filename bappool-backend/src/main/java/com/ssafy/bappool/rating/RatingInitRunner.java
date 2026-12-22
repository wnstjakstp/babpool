package com.ssafy.bappool.rating;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** 더미 데이터를 막 넣었을 때(점수 표가 비어 있을 때)만 서버 시작 시 전체 재계산을 한 번 돌린다 */
@Slf4j
@Component
@RequiredArgsConstructor
@org.springframework.core.annotation.Order(10)  // 점수 계산 먼저, AI 요약(SummaryInitRunner, 100)은 그 뒤
public class RatingInitRunner implements ApplicationRunner {
    private final RatingService ratingService;
    private final StatsCountMapper statsCountMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (statsCountMapper.count() == 0) {
            log.info("restaurant_rating_stats 가 비어 있어 전체 재계산을 시작합니다");
            ratingService.recalcAll();
        }
    }
}
