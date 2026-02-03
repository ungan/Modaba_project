package com.ssafy.s14p11c204.server.domain.game.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameStartResponseDto {
    private String type; // "GAME_START"
    private Long roomId;
    private int policeCount;
    private int thiefCount;
    private List<ParticipantInfo> participants;
    
    // 게임 구역 정보 (도넛 모양 지원)
    private List<List<List<Double>>> coordinates;
    
    // 감옥 구역 정보 (단일 다각형)
    private List<List<Double>> jailCoordinates;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantInfo {
        private Long userId;
        private String nickname;
        private PlayerRole role;
    }
}
