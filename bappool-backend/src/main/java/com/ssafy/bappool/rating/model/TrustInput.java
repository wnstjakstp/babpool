package com.ssafy.bappool.rating.model;

import lombok.Data;
import java.time.LocalDateTime;

/** 신뢰도 계산에 필요한 회원 1명의 원재료 (RatingMapper.selectTrustInput 결과) */
@Data
public class TrustInput {
    private int reviewCount;           // A: 보이는 후기 수
    private double helpfulWeight;      // H: 받은 도움돼요(누른 사람 신뢰도로 가중한 합)
    private double avgContentLength;   // Q: 평균 본문 길이
    private double photoRatio;         // Q: 사진 첨부 비율 0~1
    private double ratingStddev;       // S: 별점 표준편차
    private double extremeRatio;       // S: 1.0 또는 5.0 비율 0~1
    private int hiddenReviewCount;     // P: 신고로 숨김 확정된 후기 수
    private LocalDateTime joinedAt;    // D: 가입일
}
