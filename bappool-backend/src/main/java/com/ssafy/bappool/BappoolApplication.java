package com.ssafy.bappool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // 03:00 평점 배치, 04:00 AI 요약 배치
public class BappoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(BappoolApplication.class, args);
    }
}
