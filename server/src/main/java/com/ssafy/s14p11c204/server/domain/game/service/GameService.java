package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;

public interface GameService {

    void gameStart(Long roomId, Long userId);

    void ready(Long roomId, Long userId, boolean isReady);

    /**
     * @param userId     Controller가 뜯어다준 tag의 주체
     * @param tagRequest tag의 객체 관련 정보
     */
    void tagProcess(Long roomId, long userId, TagRequest tagRequest);

    /**
     *
     * @param userId Controller가 뜯어다준 보고의 주체
     * @param myPosition 걔의 위치
     */
    void refreshPosition(Long roomId, long userId, MyPosition myPosition);
}
