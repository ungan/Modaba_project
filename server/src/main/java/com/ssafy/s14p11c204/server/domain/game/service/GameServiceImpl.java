package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dao.GameDao;
import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service
class GameServiceImpl implements GameService {
    private final GameDao gameDao;

    @Override
    public void gameStart(Long roomId, Long userId) {
        // TODO
    }

    @Override
    public void ready(Long roomId, Long userId, boolean isReady) {
        // TODO
    }

    /**
     * Client → Server : Observer Pattern
     * @param userId Controller가 뜯어다준 tag의 주체
     * @param tagRequest tag의 객체 관련 정보
     */
    @Override
    public void tagProcess(Long roomId, long userId, TagRequest tagRequest) {

    }

    /**
     * Client → Server : Observer Pattern
     * @param userId Controller가 뜯어다준 보고의 주체
     * @param myPosition 걔의 위치
     */
    @Override
    public void refreshPosition(Long roomId, long userId, MyPosition myPosition) {
        //TODO
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
