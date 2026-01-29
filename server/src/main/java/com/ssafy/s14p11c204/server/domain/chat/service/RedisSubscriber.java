package com.ssafy.s14p11c204.server.domain.chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisSubscriber {

    private final ObjectMapper objectMapper;
    private final SimpMessageSendingOperations messagingTemplate;

    /**
     * Redis에서 메시지가 발행(Publish)되면 대기하고 있던 onMessage가 해당 메시지를 받아 처리한다.
     */
    public void sendMessage(String publishMessage) {
        try {
            log.info("RedisSubscriber received message: {}", publishMessage);
            // ChatMessage 객채로 맵핑
            ChatMessageDto chatMessage = objectMapper.readValue(publishMessage, ChatMessageDto.class);
            
            // 수신자가 지정된 경우 해당 유저의 개인 큐로 전송
            if (chatMessage.getRecipientId() != null) {
                String userDestination = "/sub/chat/user/" + chatMessage.getRecipientId();
                log.info("RedisSubscriber sending private message to: {}", userDestination);
                messagingTemplate.convertAndSend(userDestination, chatMessage);
            } else {
                // 수신자가 없으면 해당 방의 모든 구독자에게 전송
                String roomDestination = "/sub/chat/room/" + chatMessage.getRoomId();
                log.info("RedisSubscriber sending to room destination: {}", roomDestination);
                messagingTemplate.convertAndSend(roomDestination, chatMessage);
            }
        } catch (Exception e) {
            log.error("Exception {}", e);
        }
    }
}