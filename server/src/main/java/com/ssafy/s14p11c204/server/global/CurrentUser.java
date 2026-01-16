package com.ssafy.s14p11c204.server.global;

public record CurrentUser(
        long id,
        String email,
        String nickname
) {
}
