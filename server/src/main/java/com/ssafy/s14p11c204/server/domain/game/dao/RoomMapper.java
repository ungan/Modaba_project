package com.ssafy.s14p11c204.server.domain.game.dao;

import com.ssafy.s14p11c204.server.domain.game.ParticipantStatus;
import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dto.GameStartResponseDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface RoomMapper {
    // Rooms 테이블에 데이터 삽입
    void insertRoom(@Param("dto") RoomRequestDto dto, @Param("hostId") Long hostId, @Param("status") RoomStatus status);

    // 참가자 추가
    void insertParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId, @Param("status") ParticipantStatus status);

    // 유저가 참여 중인 방 ID 조회
    Optional<Long> findRoomIdByUserId(@Param("userId") Long userId);

    // 방장 ID 조회
    Optional<Long> findHostIdByRoomId(@Param("roomId") Long roomId);

    // 참가자 삭제
    void deleteParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId);

    // 남은 참가자 수 조회
    int countParticipants(@Param("roomId") Long roomId);

    // 다음 방장 후보 조회 (가장 먼저 들어온 사람)
    Optional<Long> findOldestParticipant(@Param("roomId") Long roomId);

    // 방장 변경
    void updateRoomHost(@Param("roomId") Long roomId, @Param("newHostId") Long newHostId);

    // 방 삭제
    void deleteRoom(@Param("roomId") Long roomId);

    // 방 정보 조회
    Optional<RoomRequestDto> findRoomById(@Param("roomId") Long roomId);

    // 이미 참가 중인지 확인
    boolean existsParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId);

    // 테스트 유저 생성
    void insertTestUser(@Param("email") String email, @Param("nickname") String nickname);

    // 테스트 지역 생성
    void insertTestRegion(@Param("regionId") Integer regionId, @Param("city") String city, @Param("district") String district, @Param("neighborhood") String neighborhood);

    // 이메일로 유저 ID 조회
    Optional<Long> findUserIdByEmail(@Param("email") String email);

    // 닉네임으로 유저 ID 조회
    Optional<Long> findUserIdByNickname(@Param("nickname") String nickname);

    // 유저 MMR 조회
    Optional<Integer> findUserMmr(@Param("userId") Long userId);

    // 내가 참여 중인 방 목록 조회
    List<RoomResponseDto> findMyRooms(@Param("userId") Long userId);

    // 참여하지 않은 방 목록 조회
    List<RoomResponseDto> findAvailableRooms(@Param("userId")Long userId);

    // 지역별 방 검색 (동적 쿼리)
    List<RoomResponseDto> findRoomsByRegion(@Param("city") String city, @Param("district") String district, @Param("neighborhood") String neighborhood);

    // 곧 시작할 방 조회 (1시간 전)
    List<RoomResponseDto> findRoomsStartingSoon(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    // 방 상태 변경
    void updateRoomStatus(@Param("roomId") Long roomId, @Param("status") String status);

    // MMR 기반 방 검색
    List<RoomResponseDto> findRoomsByMmr(@Param("minMmr") int minMmr, @Param("maxMmr") int maxMmr);

    // 방 참가자 목록 조회 (ID만)
    List<Long> findParticipantIds(@Param("roomId") Long roomId);

    // 참가자 역할 업데이트
    void updateParticipantRole(@Param("roomId") Long roomId, @Param("userId") Long userId, @Param("role") PlayerRole role);

    // 게임 구역(Boundary) 업데이트
    void updateRoomBoundary(@Param("roomId") Long roomId, @Param("wkt") String wkt);

    // 방의 모든 참가자 상태 업데이트
    void updateAllParticipantsStatus(@Param("roomId") Long roomId, @Param("status") ParticipantStatus status);

    // 내가 참여 중인 다른 방 ID 목록 조회
    List<Long> findOtherParticipatingRooms(@Param("userId") Long userId, @Param("currentRoomId") Long currentRoomId);

    // 특정 역할(도둑)의 모든 참가자 상태 업데이트
    void updateAllThievesStatus(@Param("roomId") Long roomId, @Param("status") ParticipantStatus status);

    // 참가자 정보(ID, 닉네임) 조회
    List<GameStartResponseDto.ParticipantInfo> findParticipantsWithNickname(@Param("roomId") Long roomId);

    // 시간 초과된 방 조회 (추가됨)
    List<Long> findTimeOverRooms(@Param("timeLimit") LocalDateTime timeLimit);
}