package com.ssafy.s14p11c204.server.domain.user.dto;

public record CurrentUser(
        long id,
        String email,
        String nickname
) {
}
