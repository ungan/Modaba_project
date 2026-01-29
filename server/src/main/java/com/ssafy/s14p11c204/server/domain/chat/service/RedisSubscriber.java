package com.ssafy.s14p11c204.server.domain.chat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

            // 1. 역직렬화 시도 (따옴표 중복 문제 해결을 위해 String으로 먼저 변환)
            // 만약 메시지가 ""{...}"" 처럼 따옴표가 두 번 감싸진 채 들어오면 readValue가 이를 벗겨줍니다.
            String unescapedMessage = publishMessage;
            if (publishMessage.startsWith("\"") && publishMessage.endsWith("\"")) {
                unescapedMessage = objectMapper.readValue(publishMessage, String.class);
            }

            JsonNode jsonNode = objectMapper.readTree(unescapedMessage);

            // 2. roomId 추출 (Null 체크 추가로 안전성 확보)
            JsonNode roomIdNode = jsonNode.get("roomId");
            if (roomIdNode == null || roomIdNode.isNull()) {
                log.error("메시지에 roomId가 없습니다! 전송을 중단합니다: {}", unescapedMessage);
                return; // 여기서 에러를 내지 않고 종료하여 다른 기능을 보호합니다.
            }
            Long roomId = roomIdNode.asLong();

            // 3. 발송 경로 설정
            String destination = "/sub/chat/room/" + roomId;

            // 4. [중요] 앱 개발자가 원하는 깨끗한 JSON 문자열로 전송
            String finalJson = objectMapper.writeValueAsString(jsonNode);

            log.info("WebSocket 전송: destination={}, payload={}", destination, finalJson);
            messagingTemplate.convertAndSend(destination, finalJson);

        } catch (Exception e) {
            log.error("Exception in RedisSubscriber: {}", e.getMessage());
        }
    }
}