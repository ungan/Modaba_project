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

        // 닉네임으로 senderId 조회 및 설정 (ID가 없을 경우)
        if (messageDto.getSenderNickname() != null && messageDto.getSenderId() == null) {
            Long senderId = roomDao.findUserIdByNickname(messageDto.getSenderNickname());
            if (senderId != null) {
                messageDto.setSenderId(senderId);
            } else {
                log.warn("존재하지 않는 닉네임입니다: {}", messageDto.getSenderNickname());
                return; 
            }
        }

        if (MessageType.ENTER.equals(messageDto.getType())) {
            messageDto.setMessage(messageDto.getSenderNickname() + "님이 입장하셨습니다.");
        } else if (MessageType.QUIT.equals(messageDto.getType())) {
            messageDto.setMessage(messageDto.getSenderNickname() + "님이 퇴장하셨습니다.");
        }
        
        if (messageDto.getSenderId() == null) {
             log.error("Sender ID is null. Message cannot be saved. Nickname: {}", messageDto.getSenderNickname());
             return;
        }

        if (messageDto.getCreatedAt() == null) {
            messageDto.setCreatedAt(LocalDateTime.now());
        }

        chatDao.save(messageDto);
        redisPublisher.publish(channelTopic, messageDto);
    }

    @Override
    public void publishMessage(ChatMessageDto messageDto) {
        // DB 저장 없이 생성 시간만 설정하고 즉시 발행
        if (messageDto.getCreatedAt() == null) {
            messageDto.setCreatedAt(LocalDateTime.now());
        }
        log.info("ChatService publishing volatile message (type: {}): {}", messageDto.getType(), messageDto);
        redisPublisher.publish(channelTopic, messageDto);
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