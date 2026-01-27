package com.ssafy.s14p11c204.server.domain.game.dao;

import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import com.ssafy.s14p11c204.server.domain.game.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class RoomDao {
    private final RoomMapper roomMapper;

    public void save(RoomRequestDto dto, Integer hostId, String status) {
        roomMapper.insertRoom(dto, hostId, status);
    }

    public void insertParticipant(Long roomId, Integer userId, String status) {
        roomMapper.insertParticipant(roomId, userId, status);
    }

    public Long findRoomIdByUserId(Integer userId) {
        return roomMapper.findRoomIdByUserId(userId);
    }

    public Integer findHostIdByRoomId(Long roomId) {
        return roomMapper.findHostIdByRoomId(roomId);
    }

    public void deleteParticipant(Long roomId, Integer userId) {
        roomMapper.deleteParticipant(roomId, userId);
    }

    public int countParticipants(Long roomId) {
        return roomMapper.countParticipants(roomId);
    }

    public Integer findOldestParticipant(Long roomId) {
        return roomMapper.findOldestParticipant(roomId);
    }

    public void updateRoomHost(Long roomId, Integer newHostId) {
        roomMapper.updateRoomHost(roomId, newHostId);
    }

    public void deleteRoom(Long roomId) {
        roomMapper.deleteRoom(roomId);
    }

    public RoomRequestDto findRoomById(Long roomId) {
        return roomMapper.findRoomById(roomId);
    }

    public boolean existsParticipant(Long roomId, Integer userId) {
        return roomMapper.existsParticipant(roomId, userId);
    }

    public void insertTestUser(String email, String nickname) {
        roomMapper.insertTestUser(email, nickname);
    }

    public void insertTestRegion(Integer regionId, String city, String district, String neighborhood) {
        roomMapper.insertTestRegion(regionId, city, district, neighborhood);
    }

    public Integer findUserIdByEmail(String email) {
        return roomMapper.findUserIdByEmail(email);
    }

    public Integer findUserIdByNickname(String nickname) {
        return roomMapper.findUserIdByNickname(nickname);
    }

    public Integer findUserMmr(Integer userId) {
        return roomMapper.findUserMmr(userId);
    }

    public List<RoomResponseDto> findMyRooms(Integer userId) {
        return roomMapper.findMyRooms(userId);
    }

    public List<RoomResponseDto> findAvailableRooms(Integer userId) {
        return roomMapper.findAvailableRooms(userId);
    }

    public List<RoomResponseDto> findRoomsByRegion(String city, String district, String neighborhood) {
        return roomMapper.findRoomsByRegion(city, district, neighborhood);
    }

    public List<RoomResponseDto> findRoomsStartingSoon(LocalDateTime startTime, LocalDateTime endTime) {
        return roomMapper.findRoomsStartingSoon(startTime, endTime);
    }

    public void updateRoomStatus(Long roomId, String status) {
        roomMapper.updateRoomStatus(roomId, status);
    }

    public List<RoomResponseDto> findRoomsByMmr(int minMmr, int maxMmr) {
        return roomMapper.findRoomsByMmr(minMmr, maxMmr);
    }

    public List<Integer> findParticipantIds(Long roomId) {
        return roomMapper.findParticipantIds(roomId);
    }

    public void updateParticipantRole(Long roomId, Integer userId, PlayerRole role) {
        roomMapper.updateParticipantRole(roomId, userId, role);
    }
}