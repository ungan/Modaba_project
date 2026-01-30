package com.ssafy.s14p11c204.server.domain.game.dto;

import com.ssafy.s14p11c204.server.domain.game.ParticipantStatus;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GameRoomDetailDto {
    private Long roomId;
    private String title;
    private RoomStatus status;
    private Long hostId;
    private List<GameParticipantDto> participants;
}
