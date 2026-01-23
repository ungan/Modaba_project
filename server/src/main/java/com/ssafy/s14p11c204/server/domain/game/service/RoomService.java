package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.RoomListResponseDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;

import java.util.List;

public interface RoomService {
    void createRoom(RoomRequestDto dto, Integer hostId);
    void leaveRoom(Long roomId, Integer userId);
    void joinRoom(Long roomId, Integer userId);
    void createTestUser(String email, String nickname);
    Integer findUserIdByEmail(String email);
    
    RoomListResponseDto findAllRooms(Integer userId);
    List<RoomResponseDto> findMyRooms(Integer userId);
    List<RoomResponseDto> findAvailableRooms(Integer userId);
    List<RoomResponseDto> findRoomsByRegion(String city, String district, String neighborhood);
}