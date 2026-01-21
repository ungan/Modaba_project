package com.ssafy.s14p11c204.server.domain.social.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.social.service.FriendService;
import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.DefaultUsers;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FriendControllerV0.class)
class FriendControllerV0Test {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private FriendService friendService;

    private final CurrentUser user = DefaultUsers.USER;

    @Nested
    @DisplayName("Happy Path: 친구 기능 정상 동작")
    class HappyPath {

        @Test
        @DisplayName("친구 신청 성공 시 202 ACCEPTED를 반환한다")
        void sendRequestSuccess() throws Exception {
            // Given
            long targetId = 2L;

            // When
            mockMvc.perform(post("/api/v0/friends/{userId}", targetId)
                            .with(user(user)) // SecurityContext에 DefaultUsers.USER 주입
                            .with(csrf()))
                    // Then
                    .andExpect(status().isAccepted());

            verify(friendService, times(1)).sendRequest(user.id(), targetId);
        }

        @Test
        @DisplayName("친구 목록 조회 성공 시 200 OK와 리스트를 반환한다")
        void showFriendsSuccess() throws Exception {
            // Given
            List<ProfileSimpleResponse> expectedList = List.of(
                    new ProfileSimpleResponse(2L, "친구1", "image1"),
                    new ProfileSimpleResponse(3L, "친구2", "image2")
            );
            given(friendService.showFriends(user.id())).willReturn(expectedList);

            // When
            MvcResult result = mockMvc.perform(get("/api/v0/friends")
                            .with(user(user)))
                    .andExpect(status().isOk())
                    .andReturn();

            // Then (민재님 스타일: 기대값, 실제값)
            String content = result.getResponse().getContentAsString();
            List<ProfileSimpleResponse> actualList = objectMapper.readValue(content,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ProfileSimpleResponse.class));

            assertEquals(expectedList.size(), actualList.size());
            assertEquals(expectedList.get(0).nickname(), actualList.get(0).nickname());
        }

        @Test
        @DisplayName("친구 신청 응답 성공 시 204 NO CONTENT를 반환한다")
        void respondRequestSuccess() throws Exception {
            // Given
            long targetId = 2L;
            Friendship.Status status = Friendship.Status.ACCEPTED;

            // When
            mockMvc.perform(patch("/api/v0/friends/{userId}", targetId)
                            .param("status", status.name())
                            .with(user(user))
                            .with(csrf()))
                    // Then
                    .andExpect(status().isNoContent());

            verify(friendService).respondRequest(user.id(), targetId, status);
        }
    }

    @Nested
    @DisplayName("Unhappy Path: 잘못된 요청 처리")
    class UnhappyPath {

        @Test
        @DisplayName("로그인하지 않은 유저가 친구 조회 시 401 UNAUTHORIZED를 반환한다")
        void showFriendsFailUnAuthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/api/v0/friends")) // user(user) 누락
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("친구 신청 응답 시 필수 파라미터(status)가 없으면 400 BAD REQUEST를 반환한다")
        void respondRequestFailBadRequest() throws Exception {
            // When & Then
            mockMvc.perform(patch("/api/v0/friends/{userId}", 2L)
                            .with(user(user))
                            .with(csrf())) // status 파라미터 누락
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("잘못된 userId(음수)로 친구 삭제 요청 시 400 수준의 에러를 기대한다")
        void cutTiesFailInvalidId() throws Exception {
            // When & Then (Validation @Positive 작동 확인)
            mockMvc.perform(delete("/api/v0/friends/{userId}", -1L)
                            .with(user(user))
                            .with(csrf()))
                    .andExpect(status().isBadRequest());
        }
    }
}