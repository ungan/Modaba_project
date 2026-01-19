package com.ssafy.s14p11c204.server.domain.social.api;

import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import com.ssafy.s14p11c204.server.domain.user.service.FriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/v0/friends")
@RestController class FriendControllerV0 {
    private final FriendService friendService;

    @PostMapping("/{userId}")
    @Operation(summary = "친구 신청", description = "{userId}를 갖고 있는 사용자에게 친구 신청합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "ACCEPTED : 신청은 일단 보냈습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 그런 사용자가 없습니다."),
    })
    ResponseEntity<Void> requestFriend(@PathVariable Long userId){
        //TODO 내부 로직은 채워넣어야 합니다!
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    @Operation(summary = "친구 조회", description = "현재 자신과 친구인 사람을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 조회에 성공했습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
    })
    ResponseEntity<List<ProfileSimpleResponse>> showFriends(){
        //TODO 내부 로직은 채워넣어야 합니다!
        return ResponseEntity.ok().body(List.of());
    }
}
