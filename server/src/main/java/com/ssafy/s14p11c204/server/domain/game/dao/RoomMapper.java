package com.ssafy.s14p11c204.server.domain.game.dao;

import com.ssafy.s14p11c204.server.domain.game.ParticipantStatus;
import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface RoomMapper {
    // Rooms 테이블에 데이터 삽입
    void insertRoom(@Param("dto") RoomRequestDto dto, @Param("hostId") Long hostId, @Param("status") RoomStatus status);

    // 참가자 추가
    void insertParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId, @Param("status") ParticipantStatus status);

    // 유저가 참여 중인 방 ID 조회
    Long findRoomIdByUserId(@Param("userId") Long userId);

    // 방장 ID 조회
    Long findHostIdByRoomId(@Param("roomId") Long roomId);

    // 참가자 삭제
    void deleteParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId);

    // 남은 참가자 수 조회
    int countParticipants(@Param("roomId") Long roomId);

    // 다음 방장 후보 조회 (가장 먼저 들어온 사람)
    Long findOldestParticipant(@Param("roomId") Long roomId);

    // 방장 변경
    void updateRoomHost(@Param("roomId") Long roomId, @Param("newHostId") Long newHostId);

    // 방 삭제
    void deleteRoom(@Param("roomId") Long roomId);

    // 방 정보 조회
    RoomRequestDto findRoomById(@Param("roomId") Long roomId);

    // 이미 참가 중인지 확인
    boolean existsParticipant(@Param("roomId") Long roomId, @Param("userId") Long userId);

    // 테스트 유저 생성
    void insertTestUser(@Param("email") String email, @Param("nickname") String nickname);

    // 테스트 지역 생성 (추가됨)
    void insertTestRegion(@Param("regionId") Integer regionId, @Param("city") String city, @Param("district") String district, @Param("neighborhood") String neighborhood);

    // 이메일로 유저 ID 조회
    Long findUserIdByEmail(@Param("email") String email);

    // 닉네임으로 유저 ID 조회
    Integer findUserIdByNickname(@Param("nickname") String nickname);

    // 유저 MMR 조회
    Integer findUserMmr(@Param("userId") Integer userId);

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
    List<Integer> findParticipantIds(@Param("roomId") Long roomId);

    // 참가자 역할 업데이트
    void updateParticipantRole(@Param("roomId") Long roomId, @Param("userId") Integer userId, @Param("role") PlayerRole role);
}