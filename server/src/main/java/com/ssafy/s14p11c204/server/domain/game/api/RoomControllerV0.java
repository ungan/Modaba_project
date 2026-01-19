package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dto.RoomOpenRequest;
import com.ssafy.s14p11c204.server.domain.game.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/rooms")
@Tag(name = "RoomController", description = "경찰과 도둑 게임과 관련된 API")
public class RoomControllerV0 {
    private final RoomService roomService;

    @PostMapping
    @Operation(summary = "새로운 게임방을 파둡니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "CREATED : 새로운 방을 파는 데 성공했습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 입력이 잘못됐습니다."),
    })
    public ResponseEntity<Void> open(@Valid @RequestBody RoomOpenRequest request) {
        //TODO 서비스 로직 구현 필요 & URI 설정
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
        return ResponseEntity.created(location).build();
    }

    @PostMapping("/{roomId}")
    @Operation(summary = "선택한 게임 참가", description = "선택한 방에 참여합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 방에 성공적으로 들어왔습니다!"),
            @ApiResponse(responseCode = "409", description = "CONFLICT : 인원 초과로 인해 들어가지 못했습니다."),
            @ApiResponse(responseCode = "404", description = "NOT FOUND : 그런 방이 없습니다."),
    })
    public ResponseEntity<Void> join(@PathVariable long roomId) {
        //TODO 로직 구현 필요
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    @Operation(summary = "현재 게임 퇴장",
            description = "현재 방에서 나갑니다. 방장이 나갔다면 방장이 양도되어야 하고, 마지막 인원이면 방이 폐쇄되어야 합니다.")
    @ApiResponse(responseCode = "204", description = "NO CONTENT : 퇴장 성공!")
    public ResponseEntity<Void> leave() {
        return ResponseEntity.noContent().build();
    }
}
