package com.ssafy.bappool.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotBlank @Pattern(regexp = "AD|ABUSE|FALSE_INFO|ETC") String reason,
        @Size(max = 300) String detail
) {}
