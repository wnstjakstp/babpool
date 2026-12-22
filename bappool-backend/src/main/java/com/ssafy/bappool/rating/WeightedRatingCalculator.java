package com.ssafy.bappool.rating;

import com.ssafy.bappool.rating.model.RatingResult;
import com.ssafy.bappool.rating.model.WeightedReview;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 음식점 가중 평점 R (명세서 2-3, 2-4). 순수 계산.
 *
 *   후기 가중치  w = (0.2 + 1.8 × T/100) × f      f = 방문 1년 이내 1.0 / 2년 이내 0.8 / 그 이상 0.6
 *   밥풀 점수    R = (Σ w·r + C·m) ÷ (Σ w + C)     m = 3.00, C = 5 (application.yml)
 *
 *   검증 예시: T 85·4.0 / T 30·5.0 / T 10·5.0 → 단순 4.67, R = 3.51
 */
@Component
public class WeightedRatingCalculator {
    private final double priorMean;
    private final double priorWeight;

    public WeightedRatingCalculator(@Value("${bappool.rating.prior-mean:3.00}") double priorMean,
                                    @Value("${bappool.rating.prior-weight:5}") double priorWeight) {
        this.priorMean = priorMean;
        this.priorWeight = priorWeight;
    }

    public double recency(LocalDate visitDate, LocalDate today) {
        if (visitDate == null) return 1.0;
        if (!visitDate.isBefore(today.minusYears(1))) return 1.0;
        if (!visitDate.isBefore(today.minusYears(2))) return 0.8;
        return 0.6;
    }

    public double weight(double trustScore, LocalDate visitDate, LocalDate today) {
        return (0.2 + 1.8 * trustScore / 100.0) * recency(visitDate, today);
    }

    public RatingResult calculate(List<WeightedReview> reviews, LocalDate today) {
        Map<Long, BigDecimal> weights = new LinkedHashMap<>();
        double sumW = 0, sumWR = 0, sumR = 0;
        int[] hist = new int[6];

        for (WeightedReview r : reviews) {
            double rating = r.getRating().doubleValue();
            double t = r.getTrustScore() == null ? 0 : r.getTrustScore().doubleValue();
            double w = weight(t, r.getVisitDate(), today);
            BigDecimal wRounded = BigDecimal.valueOf(w).setScale(3, RoundingMode.HALF_UP);
            weights.put(r.getReviewId(), wRounded);
            sumW += wRounded.doubleValue();               // 화면에 보이는 가중치와 계산이 같도록 반올림 값 사용
            sumWR += wRounded.doubleValue() * rating;
            sumR += rating;
            hist[Math.max(1, Math.min(5, (int) Math.floor(rating)))]++;
        }
        int n = reviews.size();
        BigDecimal score = n == 0 ? null : round2((sumWR + priorWeight * priorMean) / (sumW + priorWeight));
        BigDecimal simple = n == 0 ? null : round2(sumR / n);
        String histJson = String.format("{\"1\":%d,\"2\":%d,\"3\":%d,\"4\":%d,\"5\":%d}", hist[1], hist[2], hist[3], hist[4], hist[5]);

        return new RatingResult(score, simple, n, BigDecimal.valueOf(sumW).setScale(3, RoundingMode.HALF_UP),
                avg(reviews, WeightedReview::getTaste), avg(reviews, WeightedReview::getService),
                avg(reviews, WeightedReview::getMood), avg(reviews, WeightedReview::getValueForMoney),
                histJson, weights);
    }

    private static BigDecimal avg(List<WeightedReview> list, Function<WeightedReview, BigDecimal> f) {
        double sum = 0; int c = 0;
        for (WeightedReview r : list) { BigDecimal v = f.apply(r); if (v != null) { sum += v.doubleValue(); c++; } }
        return c == 0 ? null : round2(sum / c);
    }

    private static BigDecimal round2(double v) { return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP); }
}
