package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.chat.service.RedisPublisher;
import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dao.GameDao;
import com.ssafy.s14p11c204.server.domain.game.dao.GameMapper;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Transactional
@Service
public class GameServiceImpl implements GameService {
    private final GameDao gameDao;
    private final GameMapper gameMapper;
    private final RoomDao roomDao;
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;

    @Override
    public void gameStart(Long roomId, Long userId) {
        // TODO
    }

    @Override
    public void startGame(Long roomId) {
        log.info("Starting game for room {}", roomId);
        
        // 1. 방 상태 변경 (WAITING -> PLAYING)
        roomDao.updateRoomStatus(roomId, RoomStatus.PLAYING.name());

        // 2. 역할 배정
        List<Long> participantIds = roomDao.findParticipantIds(roomId);
        if (participantIds.isEmpty()) return;

        // 랜덤하게 셔플
        Collections.shuffle(participantIds);

        // TODO: 경찰/도둑 배율 조정 로직 필요 (현재는 1명만 경찰)
        for (int i = 0; i < participantIds.size(); i++) {
            PlayerRole role = (i == 0) ? PlayerRole.POLICE : PlayerRole.THIEF;
            roomDao.updateParticipantRole(roomId, participantIds.get(i), role);
        }
    }

    @Override
    public void ready(Long roomId, Long userId, boolean isReady) {
        // TODO
    }

    @Override
    public void tagProcess(Long roomId, long userId, TagRequest tagRequest) {
        // TODO
    }

    @Override
    public void refreshPosition(Long roomId, long userId, MyPosition myPosition) {
        // TODO
    }

    @Override
    @Transactional(readOnly = true)
    public com.ssafy.s14p11c204.server.domain.game.dto.GameRoomDetailDto getRoomDetail(Long roomId) {
        log.info("Fetching details for room {}", roomId);
        
        // 1. 방 기본 정보 조회 (Optional 사용)
        com.ssafy.s14p11c204.server.domain.game.dto.GameRoomDetailDto detail = 
                java.util.Optional.ofNullable(gameMapper.findGameRoomDetail(roomId))
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 방입니다: " + roomId));

        // 2. 참여자 상세 정보 조회
        List<com.ssafy.s14p11c204.server.domain.game.dto.GameParticipantDto> participants = gameMapper.findDetailedParticipants(roomId);
        
        return com.ssafy.s14p11c204.server.domain.game.dto.GameRoomDetailDto.builder()
                .roomId(detail.getRoomId())
                .title(detail.getTitle())
                .status(detail.getStatus())
                .hostId(detail.getHostId())
                .participants(participants)
                .build();
    }
}