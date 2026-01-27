package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.RoomListResponseDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RoomService {
    void createRoom(RoomRequestDto dto, Long hostId);
    void leaveRoom(Long roomId, Long userId);
    void joinRoom(Long roomId, Long userId);
    void createTestUser(String email, String nickname);
    Long findUserIdByEmail(String email);
    
    RoomListResponseDto findAllRooms(Long userId);
    List<RoomResponseDto> findMyRooms(Long userId);
    List<RoomResponseDto> findAvailableRooms(Long userId);
    List<RoomResponseDto> findRoomsByRegion(String city, String district, String neighborhood);
}