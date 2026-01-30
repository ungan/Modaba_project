package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.GameBoundaryDto;
import com.ssafy.s14p11c204.server.domain.game.dto.MyPosition;
import com.ssafy.s14p11c204.server.domain.game.dto.TagRequest;

public interface GameService {

    void startGame(Long roomId);
    void saveBoundary(Long roomId, GameBoundaryDto boundaryDto);

    // 추가된 메서드들
    void gameStart(Long roomId, Long userId);
    void ready(Long roomId, Long userId, boolean isReady);
    void tagProcess(Long roomId, Long userId, TagRequest tagRequest);
    void refreshPosition(Long roomId, Long userId, MyPosition myPosition);
    void tagProcess(Long roomId, long userId, TagRequest tagRequest);
    void refreshPosition(Long roomId, long userId, MyPosition myPosition);
    com.ssafy.s14p11c204.server.domain.game.dto.GameRoomDetailDto getRoomDetail(Long roomId);
}