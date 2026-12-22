package com.ssafy.bappool.rating;

import com.ssafy.bappool.rating.model.TrustInput;
import com.ssafy.bappool.rating.model.TrustResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TrustScoreCalculatorTest {
    private final TrustScoreCalculator calc = new TrustScoreCalculator();
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 21, 9, 0);

    @Test
    void 가입_직후_5점만_준_계정은_Lv1() {
        TrustInput in = new TrustInput();
        in.setReviewCount(5);
        in.setAvgContentLength(25);
        in.setPhotoRatio(0);
        in.setRatingStddev(0);
        in.setExtremeRatio(1.0);
        in.setJoinedAt(now.minusDays(1));
        TrustResult r = calc.calculate(in, now);
        assertThat(r.level()).isEqualTo(1);
    }

    @Test
    void 오래_성실하게_쓴_계정은_높은_등급() {
        TrustInput in = new TrustInput();
        in.setReviewCount(40);
        in.setHelpfulWeight(60);
        in.setAvgContentLength(320);
        in.setPhotoRatio(0.7);
        in.setRatingStddev(0.9);
        in.setExtremeRatio(0.2);
        in.setJoinedAt(now.minusDays(400));
        TrustResult r = calc.calculate(in, now);
        assertThat(r.level()).isGreaterThanOrEqualTo(4);
    }

    @Test
    void 신고_숨김이_많으면_최대_50퍼센트_감점() {
        TrustInput in = new TrustInput();
        in.setReviewCount(40);
        in.setHelpfulWeight(60);
        in.setAvgContentLength(320);
        in.setPhotoRatio(0.7);
        in.setRatingStddev(0.9);
        in.setJoinedAt(now.minusDays(400));
        double clean = calc.calculate(in, now).score().doubleValue();
        in.setHiddenReviewCount(9);
        double penalized = calc.calculate(in, now).score().doubleValue();
        assertThat(penalized).isCloseTo(clean * 0.5, org.assertj.core.data.Offset.offset(0.02));
    }
}
