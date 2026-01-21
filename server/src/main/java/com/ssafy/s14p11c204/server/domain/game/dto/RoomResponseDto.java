package com.ssafy.s14p11c204.server.domain.game.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
public class RoomResponseDto {
    private Long roomId;
    private String title;
    private String roomType;
    private Integer maxUser;
    private Integer currentUserCount;
    private String status;
    private LocalDateTime appointmentTime;
    private String placeName;
}