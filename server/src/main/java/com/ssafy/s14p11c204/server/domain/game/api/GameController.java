package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultRequestDto;
import com.ssafy.s14p11c204.server.domain.game.service.GameResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/game")
@Tag(name = "GameController", description = "게임 진행 및 결과 처리 API")
public class GameController {

    private final GameResultService gameResultService;

    @PostMapping("/{roomId}/result")
    @Operation(summary = "게임 종료 및 결과 처리", description = "게임이 종료되면 승리 팀을 입력받아 MMR을 정산합니다.")
    public ResponseEntity<GameResultDto> finishGame(
            @PathVariable Long roomId,
            @RequestBody GameResultRequestDto request) {
        
        GameResultDto result = gameResultService.processGameResult(roomId, request.getWinnerTeam());
        return ResponseEntity.ok(result);
    }
}