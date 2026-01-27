package com.ssafy.s14p11c204.server.domain.game.dto;

import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoomResponseDto {
    private Long roomId;
    private String title;
    private String roomType;
    private Integer maxUser;
    private Integer currentUserCount;
    private RoomStatus status;
    private LocalDateTime appointmentTime;
    private String placeName;
    private Integer regionId;
    private String regionName; // 예: "광주광역시 북구 용봉동"
}