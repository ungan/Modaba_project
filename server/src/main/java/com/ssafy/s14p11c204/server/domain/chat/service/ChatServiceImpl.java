package com.ssafy.s14p11c204.server.domain.chat.service;

import com.ssafy.s14p11c204.server.domain.chat.dao.ChatDao;
import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.dto.MessageType;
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
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;
    private static final int PAGE_SIZE = 20;

    @Override
    @Transactional
    public void saveMessage(ChatMessageDto messageDto) {
        log.info("ChatService saveMessage: {}", messageDto);
        // 입장 메시지 처리 등 필요한 로직 추가 가능
        if (MessageType.ENTER.equals(messageDto.getType())) {
            messageDto.setMessage(messageDto.getSenderNickname() + "님이 입장하셨습니다.");
            messageDto.setSenderId(null); // 시스템 메시지처럼 처리하려면 null로 하거나 특정 ID 사용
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