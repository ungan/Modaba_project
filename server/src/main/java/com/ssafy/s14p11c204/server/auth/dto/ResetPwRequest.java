package com.ssafy.s14p11c204.server.auth.dto;

import com.ssafy.s14p11c204.server.global.format.PasswordFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ResetPwRequest(
        @Schema(description = "메일로 받은 인증 토큰")
        @NotBlank String token,

        @Schema(description = "사용자 비밀번호", example = "p455!")
        @PasswordFormat String password
) {
}
