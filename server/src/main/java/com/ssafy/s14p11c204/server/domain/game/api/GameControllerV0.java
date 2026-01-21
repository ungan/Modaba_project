package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/games")
@Tag(name = "GameController", description = "경찰과 도둑 게임과 관련된 API")
class GameControllerV0 {
    @PostMapping
    @Operation(summary="게임 시작", description = "방장이 전원이 준비가 완료됐을 때 게임을 시작합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "CREATED : 게임이 시작되었습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 이미 시작된 게임입니다."),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "403", description = "FORBIDDEN : 방장이 아닙니다."),
            @ApiResponse(responseCode = "409", description = "CONFLICT : 전원의 준비가 안 됐습니다."),
    })
    public ResponseEntity<Void> gameStart(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok().build();
    }
    @PatchMapping
    @Operation(summary = "게임 준비 완료/취소", description = "본인이 게임할 준비가 (안) 되었음을 알립니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 반영되었습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 이미 시작된 게임입니다."),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "403", description = "FORBIDDEN : 방의 멤버가 아니십니다."),
    })
    public ResponseEntity<Void> ready(@AuthenticationPrincipal CurrentUser user, boolean isReady) {
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/tagging")
    @Operation(summary = "특정인을 태그함", description = "게임 종료는 서버가 계산")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 태그가 정상적으로 적용됐습니다!"),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 비로그인 상태입니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 해당 nfc에 대응되는 사용자는 플레이어가 아닙니다.")
    })
    public ResponseEntity<Void> tag(@AuthenticationPrincipal CurrentUser user, @RequestBody TagRequest tagRequest) {
        return ResponseEntity.noContent().build();
    }


}
