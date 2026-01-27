package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.chat.dto.ChatMessageDto;
import com.ssafy.s14p11c204.server.domain.chat.dto.MessageType;
import com.ssafy.s14p11c204.server.domain.chat.service.RedisPublisher;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {

    private final RoomDao roomDao;
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;

    @Transactional
    public void startGame(Long roomId) {
        log.info("Starting game for room {}", roomId);

        // 1. 방 상태 변경 (WAITING -> PLAYING)
        roomDao.updateRoomStatus(roomId, "PLAYING");

        // 2. 참여자 리스트 조회
        List<Integer> participantIds = roomDao.findParticipantIds(roomId);
        int totalCount = participantIds.size();

        // 3. 역할 배정 (Shuffle)
        Collections.shuffle(participantIds);

        // 경찰 비율 설정 (예: 3명 이하면 1명, 4명 이상이면 2명)
        int policeCount = totalCount <= 3 ? 1 : 2;

        for (int i = 0; i < totalCount; i++) {
            Integer userId = participantIds.get(i);
            PlayerRole role = (i < policeCount) ? PlayerRole.POLICE : PlayerRole.THIEF;

            // DB 업데이트
            roomDao.updateParticipantRole(roomId, userId, role);

            // (선택) 개인에게 역할 알림 전송 (여기서는 전체 채팅방에 알림)
            // 실제로는 개인에게만 보내거나, 클라이언트가 게임 시작 시 자신의 역할을 조회하도록 해야 함
        }

        // 4. 게임 시작 알림 전송
        ChatMessageDto message = ChatMessageDto.builder()
                .roomId(roomId)
                .senderId(null)
                .senderNickname("SYSTEM")
                .message("인원이 모두 모였습니다. 게임을 시작합니다! 역할을 확인해주세요.")
                .type(MessageType.EVENT)
                .createdAt(LocalDateTime.now())
                .build();

        redisPublisher.publish(channelTopic, message);
    }
}