package com.ssafy.bappool.rating.model;

import java.math.BigDecimal;

/** 신뢰도 계산 결과. 지표별 값(0~1)도 같이 돌려줘서 마이페이지(U09)에 보여준다 */
public record TrustResult(BigDecimal score, int level,
                          double a, double h, double q, double d, double s, double p) {}
