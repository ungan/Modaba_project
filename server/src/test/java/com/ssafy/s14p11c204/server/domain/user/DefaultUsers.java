package com.ssafy.s14p11c204.server.domain.user;

import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;

public class DefaultUsers {
    public static final CurrentUser USER = CurrentUser.builder()
            .id(3L)
            .email("testU@test.com")
            .nickname("dummyU")
            .password("Up455!")
            .role(User.Role.USER)
            .build();
    public static final CurrentUser ADMIN = CurrentUser.builder()
            .id(2L)
            .email("testA@test.com")
            .nickname("dummyA")
            .password("Ap455!")
            .role(User.Role.ADMIN)
            .build();
    public static final CurrentUser OWNER = CurrentUser.builder()
            .id(1L)
            .email("testO@test.com")
            .nickname("dummyO")
            .password("Op455!")
            .role(User.Role.OWNER)
            .build();
}