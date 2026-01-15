package com.ssafy.s14p11c204.server.auth.dto;

import com.ssafy.s14p11c204.server.global.format.EmailFormat;
import com.ssafy.s14p11c204.server.global.format.NicknameFormat;
import com.ssafy.s14p11c204.server.global.format.PasswordFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record SignupRequest(
        @EmailFormat @Schema(description = "사용자 이메일", example = "example@example.com")
        String email,
        @NicknameFormat @Schema(description = "사용자 닉네임 (2~10자, 특수문자 불가)", example = "포돌이123")
        String nickname,
        @PasswordFormat @Schema(description = "사용자 비밀번호", example = "p455!")
        String password
) {
}
