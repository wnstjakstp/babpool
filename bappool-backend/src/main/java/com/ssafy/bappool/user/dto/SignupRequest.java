package com.ssafy.bappool.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,20}$", message = "8~20자, 영문과 숫자를 섞어 주세요") String password,
        @NotBlank @Size(min = 2, max = 12, message = "2~12자로 입력해 주세요") String nickname
) {}
