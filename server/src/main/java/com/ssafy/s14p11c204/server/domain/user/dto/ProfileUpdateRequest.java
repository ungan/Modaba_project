package com.ssafy.s14p11c204.server.domain.user.dto;

import com.ssafy.s14p11c204.server.global.format.NicknameFormat;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.AssertTrue;

public record ProfileUpdateRequest(
        @Nullable @NicknameFormat String nickname,
        @Nullable String imageUrl
) {
    @AssertTrue
    public boolean isAnyFieldValid() {
        return nickname != null || imageUrl != null;
    }
}
