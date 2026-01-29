package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;

public interface GameService {
    void gameStart(Long roomId, Long userId);
    void startGame(Long roomId);
    void ready(Long roomId, Long userId, boolean isReady);
    void tagProcess(Long roomId, long userId, TagRequest tagRequest);
    void refreshPosition(Long roomId, long userId, MyPosition myPosition);
    com.ssafy.s14p11c204.server.domain.game.dto.GameRoomDetailDto getRoomDetail(Long roomId);
}