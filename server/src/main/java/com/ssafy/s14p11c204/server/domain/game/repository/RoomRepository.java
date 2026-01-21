package com.ssafy.s14p11c204.server.domain.game.repository;

import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;

public interface RoomRepository {
    void createRoom(RoomRequestDto dto, Integer hostId);
}