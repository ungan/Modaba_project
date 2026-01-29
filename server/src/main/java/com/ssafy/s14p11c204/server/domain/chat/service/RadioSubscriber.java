package com.ssafy.s14p11c204.server.domain.chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.chat.dto.VoiceMessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RadioSubscriber {

    private final ObjectMapper objectMapper;
    private final SimpMessageSendingOperations messagingTemplate;

    public void handleVoiceMessage(String message) {
        try {
            // JSON -> DTO
            VoiceMessageDto voiceDto = objectMapper.readValue(message, VoiceMessageDto.class);
            
            // 클라이언트에게 전송할 경로
            // 예: /sub/radio/room/{roomId}
            // 여기서 팀(Role) 정보가 있다면 /sub/radio/room/{roomId}/police 등으로 세분화 가능
            // 일단은 방 전체로 보내고, 클라이언트가 내 팀인지 확인해서 재생하게 하거나
            // 서버가 여기서 radioService를 통해 팀을 확인하고 분기할 수도 있음.
            // 하지만 Redis Pub/Sub 단계에서 이미 필터링하는 게 좋음.
            
            // 여기서는 단순 중계 (Team 필터링은 RadioService에서 Topic을 나눌 때 결정됨)
            // RadioService에서 "radio:room:1:team:POLICE"로 쏘면 여기로 옴.
            
            // 팀별 구독 경로 (예: /sub/voice/team/1/POLICE)
            String destination = String.format("/sub/voice/team/%d/%s", 
                                              voiceDto.getRoomId(), voiceDto.getTeam());
            
            // Echo 방지 등은 클라이언트에서 처리하거나 필요 시 여기서 로직 추가
            
            messagingTemplate.convertAndSend(destination, voiceDto);
            
        } catch (Exception e) {
            log.error("Error processing voice message", e);
        }
    }
}
