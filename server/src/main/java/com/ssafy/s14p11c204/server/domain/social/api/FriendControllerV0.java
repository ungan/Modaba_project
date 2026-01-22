package com.ssafy.s14p11c204.server.domain.social.api;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import com.ssafy.s14p11c204.server.domain.social.service.FriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/friends")
class FriendControllerV0 {
    private final FriendService friendService;

    @PostMapping("/{userId}")
    @Operation(summary = "친구 신청", description = "{userId}를 갖고 있는 사용자에게 친구 신청합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "ACCEPTED : 신청은 일단 보냈습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 그런 사용자가 없습니다."),
            @ApiResponse(responseCode = "409", description = "CONFLICT : 이미 요청이 보내졌거나 본인입니다."),
    })
    ResponseEntity<Void> sendRequest(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable @Positive long userId
    ) {
        friendService.sendRequest(currentUser.id(), userId);
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    @Operation(summary = "친구 조회", description = "현재 자신과 친구인 사람을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 조회에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
    })
    ResponseEntity<List<ProfileSimpleResponse>> showFriends(
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<ProfileSimpleResponse> friendList = friendService.showRelations(currentUser.id(), Friendship.Status.ACCEPTED);
        return ResponseEntity.ok().body(friendList);
    }

    @GetMapping("/pending")
    @Operation(summary = "친구 신청 조회", description = "친구 신청을 한 사람들을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 조회에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
    })
    ResponseEntity<List<ProfileSimpleResponse>> showPending(
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<ProfileSimpleResponse> pendingList = friendService.showRelations(currentUser.id(), Friendship.Status.PENDING);
        return ResponseEntity.ok().body(pendingList);
    }

    @GetMapping("/blocked")
    @Operation(summary = "차단자 조회", description = "현재 자신이 차단한 사람을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 조회에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
    })
    ResponseEntity<List<ProfileSimpleResponse>> showBlocked(
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<ProfileSimpleResponse> blockedList = friendService.showRelations(currentUser.id(), Friendship.Status.REJECTED);
        return ResponseEntity.ok().body(blockedList);
    }

    @PatchMapping("/{userId}")
    @Operation(summary = "친구 신청 응답", description = "현재 응답 온 특정 친구 관계에 응답합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 응답에 성공했습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 응답 내용이 이상합니다."),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 해당 사용자 혹은 해당 사용자에게서 온 신청이 없습니다."),
    })
    ResponseEntity<Void> respondRequest(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable long userId,
            @NotNull Friendship.Status status
    ) {
        friendService.updateRelation(currentUser.id(), userId, status);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "친구 삭제 & 차단 해제", description = "현재 친구 관계를 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 친구 관계 변동에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 해당 사용자가 없거나 이미 친구가 아닙니다."),
    })
    ResponseEntity<Void> unfriend(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable @Positive long userId
    ) {
        friendService.updateRelation(currentUser.id(), userId, Friendship.Status.PENDING);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/block/{userId}")
    @Operation(summary = "친구 차단", description = "특정 id를 갖고 있는 사람을 차단합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 친구 관계 변동에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 해당 사용자가 없거나 이미 친구가 아닙니다."),
    })
    ResponseEntity<Void> block(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable @Positive long userId
    ) {
        friendService.updateRelation(currentUser.id(), userId, Friendship.Status.REJECTED);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/block/{userId}")
    @Operation(summary = "양방향 친구 차단 해제", description = "특정 id를 갖고 있는 사람을 차단 해제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 친구 관계 변동에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 해당 사용자가 없거나 이미 친구가 아닙니다."),
    })
    ResponseEntity<Void> unblock(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable @Positive long userId
    ) {
        friendService.updateRelation(currentUser.id(), userId, Friendship.Status.PENDING);
        return ResponseEntity.noContent().build();
    }
}
