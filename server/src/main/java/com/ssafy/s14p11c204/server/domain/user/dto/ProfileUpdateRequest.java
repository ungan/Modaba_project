package com.ssafy.s14p11c204.server.domain.user.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ssafy.s14p11c204.server.global.format.NicknameFormat;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.AssertTrue;

public record ProfileUpdateRequest(
        @Nullable @NicknameFormat String nickname,
        @Nullable String imageUrl
) {
    @JsonIgnore
    @AssertTrue(message = "닉네임 또는 이미지 URL 중 하나는 필수입니다.")
    public boolean isAnyFieldValid() {
        return nickname != null || imageUrl != null;
    }
}
