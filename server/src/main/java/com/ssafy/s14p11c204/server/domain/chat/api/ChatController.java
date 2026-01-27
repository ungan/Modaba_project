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
        log.info("ChatController received message: {}", message);

        // Principal에서 인증 정보 추출
        Authentication authentication = (Authentication) principal;
        CurrentUser currentUser = (CurrentUser) authentication.getPrincipal();

        // 메시지에 보낸 사람 정보 설정 (클라이언트가 보낸 값 무시)
        message.setSenderId(currentUser.id());
        message.setSenderNickname(currentUser.nickname());

        // 메시지 저장 및 Redis 발행
        chatService.saveMessage(message);
    }

    @GetMapping("/api/v0/chat/rooms/{roomId}/messages")
    @Operation(summary = "채팅 내역 조회", description = "채팅방의 이전 대화 내역을 조회합니다. (페이징)")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @PathVariable Long roomId,
            @RequestParam(required = false) Long lastLogId) {
        return ResponseEntity.ok(chatService.getMessages(roomId, lastLogId));
    }
}