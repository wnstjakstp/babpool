package com.ssafy.bappool.rating;

import com.ssafy.bappool.rating.model.RatingResult;
import com.ssafy.bappool.rating.model.WeightedReview;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** 명세서 2-5 검증 예시를 그대로 정답으로 쓴다. DB 없이 바로 돈다: ./mvnw test */
class WeightedRatingCalculatorTest {
    private final WeightedRatingCalculator calc = new WeightedRatingCalculator(3.00, 5);
    private final LocalDate today = LocalDate.of(2026, 12, 21);

    @Test
    void 명세서_예시_단순평균_467_가중평점_351() {
        LocalDate recent = today.minusDays(10);
        List<WeightedReview> reviews = List.of(
                WeightedReview.of(1, 4.0, 85, recent),   // Lv5, w = 1.73
                WeightedReview.of(2, 5.0, 30, recent),   // Lv2, w = 0.74
                WeightedReview.of(3, 5.0, 10, recent));  // Lv1, w = 0.38

        RatingResult r = calc.calculate(reviews, today);

        assertThat(r.weights().get(1L)).isEqualByComparingTo("1.730");
        assertThat(r.weights().get(2L)).isEqualByComparingTo("0.740");
        assertThat(r.weights().get(3L)).isEqualByComparingTo("0.380");
        assertThat(r.weightSum()).isEqualByComparingTo("2.850");
        assertThat(r.simpleAvg()).isEqualByComparingTo("4.67");
        assertThat(r.weightedScore()).isEqualByComparingTo("3.51");
        assertThat(RatingBadge.collecting(r.weightSum())).isTrue();   // Σw < 3 → 평가 수집 중
        assertThat(RatingBadge.of(r.weightedScore())).isEqualTo(RatingBadge.RECOMMENDED);
    }

    @Test
    void 후기가_없으면_점수는_null() {
        RatingResult r = calc.calculate(List.of(), today);
        assertThat(r.weightedScore()).isNull();
        assertThat(r.reviewCount()).isZero();
    }

    @Test
    void 오래된_방문은_가중치가_줄어든다() {
        assertThat(calc.recency(today.minusMonths(6), today)).isEqualTo(1.0);
        assertThat(calc.recency(today.minusMonths(18), today)).isEqualTo(0.8);
        assertThat(calc.recency(today.minusYears(3), today)).isEqualTo(0.6);
    }

    @Test
    void 신규계정_5점_몰아주기는_점수를_크게_못_올린다() {
        LocalDate recent = today.minusDays(1);
        List<WeightedReview> spam = List.of(
                WeightedReview.of(1, 5.0, 0, recent), WeightedReview.of(2, 5.0, 0, recent),
                WeightedReview.of(3, 5.0, 0, recent), WeightedReview.of(4, 5.0, 0, recent));
        BigDecimal score = calc.calculate(spam, today).weightedScore();
        assertThat(score.doubleValue()).isLessThan(3.5);   // 5.0 이 4개여도 3.5 미만
    }
}
