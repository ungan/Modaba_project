package com.ssafy.s14p11c204.server.domain.social.api;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.social.service.FriendService;
import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FriendControllerV0.class)
class FriendControllerV0Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FriendService friendService;

    // 가짜 로그인 유저 (id = 1)
    private final CurrentUser mockUser = CurrentUser.builder().id(1L).email("mock@mock.ito").nickname("mock").role(User.Role.USER).build();
    private final long TARGET_ID = 2L;

    // --- 1. 친구 신청 (sendRequest) ---

    @Test
    @DisplayName("[Happy] 친구 신청: 정상적인 ID로 신청 시 202 Accepted")
    void sendRequest_Success() throws Exception {
        mockMvc.perform(post("/api/v0/friends/{userId}", TARGET_ID)
                        .with(csrf())
                        .with(user(mockUser))) // 가짜 유저 주입
                .andExpect(status().isAccepted());

        verify(friendService).sendRequest(mockUser.id(), TARGET_ID);
    }

    @Test
    @DisplayName("[Unhappy] 친구 신청: 잘못된 ID(음수) 전달 시 400 Bad Request")
    void sendRequest_InvalidId_BadRequest() throws Exception {
        mockMvc.perform(post("/api/v0/friends/-1")
                        .with(csrf())
                        .with(user(mockUser)))
                .andExpect(status().isBadRequest()); // @Positive 검증
    }

    // --- 2. 친구 목록 조회 (showFriends) ---

    @Test
    @DisplayName("[Happy] 친구 목록 조회: 200 OK 및 데이터 반환")
    void showFriends_Success() throws Exception {
        given(friendService.showFriends(mockUser.id()))
                .willReturn(List.of(new ProfileSimpleResponse(TARGET_ID, "도둑_A", "url")));

        mockMvc.perform(get("/api/v0/friends")
                        .with(user(mockUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nickname").value("도둑_A"));
    }

    // --- 3. 친구 신청 응답 (respondRequest) ---

    @Test
    @DisplayName("[Happy] 신청 응답: ACCEPTED 전달 시 204 No Content")
    void respondRequest_Success() throws Exception {
        mockMvc.perform(patch("/api/v0/friends/{userId}", TARGET_ID)
                        .param("status", "ACCEPTED") // 쿼리 파라미터 혹은 폼 데이터
                        .with(csrf())
                        .with(user(mockUser)))
                .andExpect(status().isNoContent());

        verify(friendService).respondRequest(eq(mockUser.id()), eq(TARGET_ID), any(Friendship.Status.class));
    }

    @Test
    @DisplayName("[Unhappy] 신청 응답: 필수 파라미터(status) 누락 시 400 Bad Request")
    void respondRequest_MissingStatus_BadRequest() throws Exception {
        mockMvc.perform(patch("/api/v0/friends/{userId}", TARGET_ID)
                        .with(csrf())
                        .with(user(mockUser)))
                .andExpect(status().isBadRequest()); // @NotNull 검증
    }

    // --- 4. 친구 삭제 (cutTies) ---

    @Test
    @DisplayName("[Happy] 친구 삭제: 정상 요청 시 204 No Content")
    void cutTies_Success() throws Exception {
        mockMvc.perform(delete("/api/v0/friends/{userId}", TARGET_ID)
                        .with(csrf())
                        .with(user(mockUser)))
                .andExpect(status().isNoContent());

        verify(friendService).cutTies(mockUser.id(), TARGET_ID);
    }
}