package com.ssafy.s14p11c204.server.domain.chat.service;

import com.ssafy.s14p11c204.server.domain.chat.dao.ChatDao;
import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatDao chatDao;
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;
    
    // 페이지 크기 상수 정의
    private static final int PAGE_SIZE = 20;

    @Override
    @Transactional
    public void saveMessage(ChatMessageDto messageDto) {
        // 컨트롤러에서 senderId를 보장하므로, 여기서 다시 조회할 필요 없음
        if (messageDto.getSenderId() == null) {
            throw new IllegalArgumentException("발신자 정보(senderId)가 없습니다.");
        }

        // 시간 설정 및 저장
        messageDto.setCreatedAt(LocalDateTime.now());
        chatDao.save(messageDto);
        
        // Redis 발행
        redisPublisher.publish(channelTopic, messageDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDto> getMessages(Long roomId, Long lastLogId) {
        // 검색 기준 시간 설정 (처음 조회 시 최근 24시간)
        LocalDateTime since = null;
        if (lastLogId == null) {
            since = LocalDateTime.now().minusHours(24);
        }

        // 4개의 인자를 모두 전달하여 호출
        return chatDao.findMessages(roomId, lastLogId, PAGE_SIZE, since);
    }
}
