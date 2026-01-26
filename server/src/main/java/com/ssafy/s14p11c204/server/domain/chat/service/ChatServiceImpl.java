package com.ssafy.s14p11c204.server.domain.chat.service;

import com.ssafy.s14p11c204.server.domain.chat.dao.ChatDao;
import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.dto.MessageType;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    private final ChatDao chatDao;
    private final RoomDao roomDao; // 유저 조회용
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;
    private static final int PAGE_SIZE = 20;

    @Override
    @Transactional
    public void saveMessage(ChatMessageDto messageDto) {
        log.info("ChatService saveMessage: {}", messageDto);

        // 닉네임으로 senderId 조회 및 설정
        if (messageDto.getSenderNickname() != null && messageDto.getSenderId() == null) {
            Integer senderId = roomDao.findUserIdByNickname(messageDto.getSenderNickname());
            if (senderId != null) {
                messageDto.setSenderId(senderId);
            } else {
                log.warn("존재하지 않는 닉네임입니다: {}", messageDto.getSenderNickname());
                // 존재하지 않는 유저의 메시지는 저장하지 않음
                return; 
                // 또는 throw new IllegalArgumentException("존재하지 않는 닉네임입니다.");
            }
        }

        // 입장 메시지 처리 등 필요한 로직 추가 가능
        if (MessageType.ENTER.equals(messageDto.getType())) {
            messageDto.setMessage(messageDto.getSenderNickname() + "님이 입장하셨습니다.");
            // messageDto.setSenderId(null); // DB NOT NULL 제약조건 때문에 주석 처리
        }
        
        // senderId가 없으면 저장 불가 (DB 에러 방지)
        if (messageDto.getSenderId() == null) {
             log.error("Sender ID is null. Message cannot be saved. Nickname: {}", messageDto.getSenderNickname());
             return;
        }

        // 생성 시간 설정 (DB 저장 전)
        if (messageDto.getCreatedAt() == null) {
            messageDto.setCreatedAt(LocalDateTime.now());
        }

        // DB 저장
        chatDao.save(messageDto);
        log.info("ChatService saved to DB");
        
        // Redis 발행 (구독자들에게 메시지 전송)
        redisPublisher.publish(channelTopic, messageDto);
        log.info("ChatService published to Redis");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDto> getMessages(Long roomId, Long lastLogId) {
        LocalDateTime since = null;
        if (lastLogId == null) {
            // 첫 진입 시 최근 24시간 내역만 조회
            since = LocalDateTime.now().minusHours(24);
        }
        return chatDao.findMessages(roomId, lastLogId, PAGE_SIZE, since);
    }
}