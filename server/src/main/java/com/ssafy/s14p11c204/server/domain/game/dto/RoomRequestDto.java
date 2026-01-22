package com.ssafy.s14p11c204.server.domain.game.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
public class RoomRequestDto {
    private Long roomId; // DB에서 생성된 ID 저장용
    private String title;
    private String roomType;      // APPOINTMENT, KYUNGDO
    private Integer maxUser;
    private LocalDateTime appointmentTime;
    private String placeName;
    private Double targetLat;
    private Double targetLng;
    private String status; // 방 상태 (WAITING, PLAYING 등)
    private Integer regionId; // 지역 ID 추가
}