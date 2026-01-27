package com.ssafy.s14p11c204.server.domain.game.dao;

import com.ssafy.s14p11c204.server.domain.game.ParticipantStatus;
import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class RoomDao {
    private final RoomMapper roomMapper;

    public void save(RoomRequestDto dto, Long hostId, RoomStatus status) {
        roomMapper.insertRoom(dto, hostId, status);
    }

    public void insertParticipant(Long roomId, Long userId, ParticipantStatus status) {
        roomMapper.insertParticipant(roomId, userId, status);
    }

    public Long findRoomIdByUserId(Long userId) {
        return roomMapper.findRoomIdByUserId(userId);
    }

    public Long findHostIdByRoomId(Long roomId) {
        return roomMapper.findHostIdByRoomId(roomId);
    }

    public void deleteParticipant(Long roomId, Long userId) {
        roomMapper.deleteParticipant(roomId, userId);
    }

    public int countParticipants(Long roomId) {
        return roomMapper.countParticipants(roomId);
    }

    public Long findOldestParticipant(Long roomId) {
        return roomMapper.findOldestParticipant(roomId);
    }

    public void updateRoomHost(Long roomId, Long newHostId) {
        roomMapper.updateRoomHost(roomId, newHostId);
    }

    public void deleteRoom(Long roomId) {
        roomMapper.deleteRoom(roomId);
    }

    public RoomRequestDto findRoomById(Long roomId) {
        return roomMapper.findRoomById(roomId);
    }

    public boolean existsParticipant(Long roomId, Long userId) {
        return roomMapper.existsParticipant(roomId, userId);
    }

    public void insertTestUser(String email, String nickname) {
        roomMapper.insertTestUser(email, nickname);
    }

    public Long findUserIdByEmail(String email) {
        return roomMapper.findUserIdByEmail(email);
    }

    public List<RoomResponseDto> findMyRooms(Long userId) {
        return roomMapper.findMyRooms(userId);
    }

    public List<RoomResponseDto> findAvailableRooms(Long userId) {
        return roomMapper.findAvailableRooms(userId);
    }

    public List<RoomResponseDto> findRoomsByRegion(String city, String district, String neighborhood) {
        return roomMapper.findRoomsByRegion(city, district, neighborhood);
    }
}