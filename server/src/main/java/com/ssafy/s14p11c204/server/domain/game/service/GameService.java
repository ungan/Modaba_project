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
import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public abstract class GameService {

    private final RoomDao roomDao;
    private final RedisPublisher redisPublisher;
    private final ChannelTopic channelTopic;

    abstract void gameStart(Long roomId, Long userId);

    @Transactional
    public void startGame(Long roomId) {
        log.info("Starting game for room {}", roomId);
        // 1. 방 상태 변경 (WAITING -> PLAYING)
        roomDao.updateRoomStatus(roomId, "PLAYING");
    }

    abstract void ready(Long roomId, Long userId, boolean isReady);

    /**
     * @param userId     Controller가 뜯어다준 tag의 주체
     * @param tagRequest tag의 객체 관련 정보
     */
    abstract void tagProcess(Long roomId, long userId, TagRequest tagRequest);

    /**
     *
     * @param userId Controller가 뜯어다준 보고의 주체
     * @param myPosition 걔의 위치
     */
    abstract void refreshPosition(Long roomId, long userId, MyPosition myPosition);
}
