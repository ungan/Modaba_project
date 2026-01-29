package com.ssafy.s14p11c204.server.domain.game.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LocationMessageDto {
    public enum MessageType {
        LOCATION,       // 위치 업데이트
        ARREST_REQUEST, // 검거 요청 (경찰 -> 도둑)
        ESCAPE_REQUEST, // 탈출 요청 (도둑 -> 본부?)
        LOCATION_UPDATE, // (서버->클라) 위치 정보 전파
        ARREST_RESULT   // (서버->클라) 검거 결과
    }

    private MessageType type;
    private Long roomId;
    private String senderNickname; // 보낸 사람
    private Double lat;
    private Double lng;
    
    // 검거 요청 시 사용
    private String targetNickname; // 잡으려는 대상
    
    // 응답 시 사용
    private String message; // 결과 메시지 ("검거 성공!", "거리가 멉니다" 등)
    private boolean success; // 성공 여부
}