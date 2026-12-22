package com.ssafy.bappool.review.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** API-R02 작성 / R04 수정 공용 본문 */
public record ReviewRequest(
        @NotNull @DecimalMin("1.0") @DecimalMax("5.0") BigDecimal rating,
        @DecimalMin("1.0") @DecimalMax("5.0") BigDecimal taste,
        @DecimalMin("1.0") @DecimalMax("5.0") BigDecimal service,
        @DecimalMin("1.0") @DecimalMax("5.0") BigDecimal mood,
        @DecimalMin("1.0") @DecimalMax("5.0") BigDecimal valueForMoney,
        @NotBlank @Size(min = 20, max = 1000, message = "20~1000자로 써 주세요") String content,
        @NotNull @PastOrPresent(message = "오늘 이전 날짜여야 해요") LocalDate visitDate,
        @Size(max = 5, message = "사진은 5장까지") List<String> imageUrls
) {}
