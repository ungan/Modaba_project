package com.ssafy.s14p11c204.server.domain.user;

public record User(
        Long id,
        String email,
        String nickname,
        String password,
        Role role
) {
    public enum Role{
        USER,
        ADMIN,
        OWNER,
    }
}