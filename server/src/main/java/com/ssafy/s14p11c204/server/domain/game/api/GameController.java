package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dto.GameBoundaryDto;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultRequestDto;
import com.ssafy.s14p11c204.server.domain.game.service.GameResultService;
import com.ssafy.s14p11c204.server.domain.game.service.GameService;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser; // 이 부분 추가됨
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // 이 부분 추가됨
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/games")
@Tag(name = "GameController", description = "게임 진행 및 결과 처리 API")
public class GameController {

    private final GameResultService gameResultService;
    private final GameService gameService;

    @PostMapping("/{roomId}")
    @Operation(summary = "게임 시작", description = "방장이 전원이 준비가 완료됐을 때 게임을 시작합니다.")
    public ResponseEntity<Void> gameStart(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CurrentUser user) {

        // gameService의 gameStart 호출
        // user.id()가 빨간 줄이라면 user.getId() 인지 확인이 필요할 수 있습니다.
        gameService.gameStart(roomId, user.id());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{roomId}/result")
    @Operation(summary = "게임 종료 및 결과 처리", description = "게임이 종료되면 승리 팀을 입력받아 MMR을 정산합니다.")
    public ResponseEntity<GameResultDto> finishGame(
            @PathVariable Long roomId,
            @RequestBody GameResultRequestDto request) {

        GameResultDto result = gameResultService.processGameResult(roomId, request.getWinnerTeam());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{roomId}/boundary")
    @Operation(summary = "게임 구역 설정", description = "방장이 설정한 게임 구역(Polygon)을 저장합니다.")
    public ResponseEntity<Void> setGameBoundary(
            @PathVariable Long roomId,
            @RequestBody GameBoundaryDto boundaryDto) {

        gameService.saveBoundary(roomId, boundaryDto);
        return ResponseEntity.ok().build();
    }
}