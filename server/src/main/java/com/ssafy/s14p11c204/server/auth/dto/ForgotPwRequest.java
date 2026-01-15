package com.ssafy.s14p11c204.server.auth.dto;


import com.ssafy.s14p11c204.server.global.format.EmailFormat;
import io.swagger.v3.oas.annotations.media.Schema;

public record ForgotPwRequest(
        @Schema(description = "사용자 이메일", example = "example@example.com")
        @EmailFormat String email
) {
}
