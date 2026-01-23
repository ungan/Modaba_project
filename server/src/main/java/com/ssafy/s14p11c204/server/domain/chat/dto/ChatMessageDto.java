package com.ssafy.s14p11c204.server.domain.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageDto {
    private Long logId;           // 로그 ID (DB 저장 후 생성)
    private Long roomId;          // 방 번호
    private Integer senderId;     // 보낸 사람 ID
    private String senderNickname; // 보낸 사람 닉네임 (편의상 추가)
    private String message;       // 메시지 내용
    private MessageType type;     // 메시지 타입
    private LocalDateTime createdAt; // 생성 시간
}