package com.ssafy.s14p11c204.server.domain.chat.api;

import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.service.ChatService;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "ChatController", description = "채팅 API")
public class ChatController {

    private final ChatService chatService;

    /**
     * websocket "/pub/chat/message"로 들어오는 메시징을 처리한다.
     */
    @MessageMapping("/chat/message")
    public void message(ChatMessageDto message, Principal principal) {
        log.debug("ChatController received message: {}", message);

        // Principal에서 인증 정보 추출
        if (principal instanceof Authentication authentication && authentication.getPrincipal() instanceof CurrentUser currentUser) {
            // 메시지에 보낸 사람 정보 설정 (클라이언트가 보낸 값 무시)
            message.setSenderId(currentUser.id());
            message.setSenderNickname(currentUser.nickname());
        }

        // Optional을 사용하여 타입이 null일 경우 기본값 TALK 설정
        java.util.Optional.ofNullable(message.getType())
                .ifPresentOrElse(
                        type -> {}, // 값이 있으면 그대로 둠
                        () -> {
                            log.warn("Message type is null, defaulting to TALK for message: {}", message);
                            message.setType(com.ssafy.s14p11c204.server.domain.chat.dto.MessageType.TALK);
                        }
                );

        switch (message.getType()) {
            case TALK, ENTER, QUIT, CAPTURE, UNLEASH -> chatService.saveMessage(message);
            case OFFER, ANSWER, CANDIDATE -> chatService.publishMessage(message);
            default -> {
                log.warn("Unknown message type: {}", message.getType());
                chatService.publishMessage(message);
            }
        }
    }

    @GetMapping("/api/v0/chat/rooms/{roomId}/messages")
    @Operation(summary = "채팅 내역 조회", description = "채팅방의 이전 대화 내역을 조회합니다. (페이징)")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @PathVariable Long roomId,
            @RequestParam(required = false) Long lastLogId) {
        return ResponseEntity.ok(chatService.getMessages(roomId, lastLogId));
    }
}