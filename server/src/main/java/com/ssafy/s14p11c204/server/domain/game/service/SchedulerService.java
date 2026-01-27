package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.dto.MessageType;
import com.ssafy.s14p11c204.server.domain.chat.service.RedisPublisher;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final RoomDao roomDao;
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;

    // 1분마다 실행
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void checkUpcomingRooms() {
        LocalDateTime now = LocalDateTime.now();
        // 1시간 뒤 ~ 1시간 1분 뒤 사이에 시작하는 방 조회
        LocalDateTime startTime = now.plusHours(1);
        LocalDateTime endTime = startTime.plusMinutes(1);

        log.info("Scheduler running at {}. Searching rooms between {} and {}", now, startTime, endTime);

        List<RoomResponseDto> rooms = roomDao.findRoomsStartingSoon(startTime, endTime);
        log.info("Found {} rooms starting soon.", rooms.size());

        for (RoomResponseDto room : rooms) {
            log.info("Room {} is starting soon. Sending notification.", room.getRoomId());

            // 1. 방 상태 변경 (WAITING -> PLAYING or TRACKING)
            // 여기서는 PLAYING으로 변경한다고 가정
            roomDao.updateRoomStatus(room.getRoomId(), "PLAYING");

            // 2. 채팅방에 시스템 메시지 전송
            ChatMessageDto message = ChatMessageDto.builder()
                    .roomId(room.getRoomId())
                    .senderId(null) // 시스템 메시지
                    .senderNickname("SYSTEM")
                    .message("약속 시간 1시간 전입니다. 위치 공유가 시작됩니다!")
                    .type(MessageType.EVENT)
                    .createdAt(now)
                    .build();

            redisPublisher.publish(channelTopic, message);
        }
    }
}