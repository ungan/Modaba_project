package com.ssafy.s14p11c204.server.domain.chat.service;

import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.dto.MessageType;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.service.RoomService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomDao roomDao;

    private String nickname = "채팅테스트유저";
    private Long roomId;

    @BeforeEach
    void setUp() {
        // 0. 테스트용 지역 생성
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");

        // 1. 유저 생성
        roomService.createTestUser("chat@test.com", nickname);

        // 2. 방 생성 (userId 대신 nickname 전달)
        RoomRequestDto roomRequest = RoomRequestDto.builder()
                .title("채팅 테스트 방")
                .roomType("KYUNGDO")
                .maxUser(4)
                .appointmentTime(LocalDateTime.now().plusHours(1))
                .placeName("강남역")
                .targetLat(37.4979)
                .targetLng(127.0276)
                .regionId(960)
                .build();
        roomService.createRoom(roomRequest, nickname);
        roomId = roomRequest.getRoomId();
    }

    @Test
    @DisplayName("메시지 저장 및 조회 테스트")
    void saveAndGetMessage() {
        // given
        ChatMessageDto messageDto = ChatMessageDto.builder()
                .roomId(roomId)
                .senderNickname(nickname)
                .message("안녕하세요!")
                .type(MessageType.TALK)
                .build();

        // when
        chatService.saveMessage(messageDto);

        // then
        List<ChatMessageDto> messages = chatService.getMessages(roomId, null);
        assertThat(messages).isNotEmpty();
        
        ChatMessageDto savedMessage = messages.get(0);
        assertThat(savedMessage.getMessage()).isEqualTo("안녕하세요!");
        assertThat(savedMessage.getSenderNickname()).isEqualTo(nickname);
        assertThat(savedMessage.getSenderId()).isNotNull();
    }

    @Test
    @DisplayName("입장 메시지 자동 변환 테스트")
    void enterMessage() {
        // given
        ChatMessageDto messageDto = ChatMessageDto.builder()
                .roomId(roomId)
                .senderNickname(nickname)
                .type(MessageType.ENTER)
                .build();

        // when
        chatService.saveMessage(messageDto);

        // then
        List<ChatMessageDto> messages = chatService.getMessages(roomId, null);
        ChatMessageDto savedMessage = messages.get(0);

        assertThat(savedMessage.getMessage()).contains("님이 입장하셨습니다.");
    }

    @Test
    @DisplayName("존재하지 않는 닉네임으로 메시지 전송 시 저장 안 됨")
    void unknownNickname() {
        // given
        String unknownNickname = "유령유저";
        ChatMessageDto messageDto = ChatMessageDto.builder()
                .roomId(roomId)
                .senderNickname(unknownNickname)
                .message("나는 누구인가")
                .type(MessageType.TALK)
                .build();

        // when
        chatService.saveMessage(messageDto);

        // then
        List<ChatMessageDto> messages = chatService.getMessages(roomId, null);
        assertThat(messages).isEmpty();
    }
}
