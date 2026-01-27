package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import com.ssafy.s14p11c204.server.global.util.IntegrationTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomServiceTest implements IntegrationTestUtil {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomDao roomDao;

    private Long hostId;
    private Long userId;
    private String hostNickname = "테스트방장";
    private String userNickname = "테스트참가자";

    @BeforeEach
    void setUp() {
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");
        roomService.createTestUser("host@test.com", hostNickname);
        roomService.createTestUser("user@test.com", userNickname);
        hostId = roomDao.findUserIdByEmail("host@test.com");
        userId = roomDao.findUserIdByEmail("user@test.com");
    }

    @Test
    @DisplayName("방 생성 성공 테스트")
    void createRoom() {
        // given
        RoomRequestDto request = RoomRequestDto.builder()
                .title("테스트 방")
                .roomType("KYUNGDO")
                .maxUser(4)
                .appointmentTime(LocalDateTime.now().plusHours(2))
                .placeName("서울역")
                .targetLat(37.5547)
                .targetLng(126.9707)
                .regionId(960)
                .build();

        // when
        roomService.createRoom(request, hostId);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(hostId);
        assertEquals(1, myRooms.size());
        assertEquals("테스트 방", myRooms.get(0).getTitle());
        assertEquals(hostNickname, myRooms.get(0).getHostNickname());
    }

    @Test
    @DisplayName("방 참가 성공 테스트")
    void joinRoom() {
        // given
        RoomRequestDto request = RoomRequestDto.builder()
                .title("참가 테스트 방")
                .roomType("KYUNGDO")
                .maxUser(4)
                .regionId(960)
                .build();
        roomService.createRoom(request, hostId);
        Long roomId = request.getRoomId();

        // when
        roomService.joinRoom(roomId, userId);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(userId);
        assertEquals(1, myRooms.size());
        assertEquals(roomId, myRooms.get(0).getRoomId());
        
        int count = roomDao.countParticipants(roomId);
        assertEquals(2, count);
    }

    @Test
    @DisplayName("중복 참가 예외 테스트")
    void joinRoom_Duplicate() {
        // given
        RoomRequestDto request = RoomRequestDto.builder()
                .title("중복 참가 방")
                .roomType("KYUNGDO")
                .maxUser(4)
                .regionId(960)
                .build();
        roomService.createRoom(request, hostId);
        Long roomId = request.getRoomId();

        // when & then
        assertThrows(IllegalStateException.class, () -> roomService.joinRoom(roomId, hostId));
    }

    @Test
    @DisplayName("방 퇴장 테스트")
    void leaveRoom() {
        // given
        RoomRequestDto request = RoomRequestDto.builder()
                .title("퇴장 테스트 방")
                .roomType("KYUNGDO")
                .maxUser(4)
                .regionId(960)
                .build();
        roomService.createRoom(request, hostId);
        Long roomId = request.getRoomId();
        roomService.joinRoom(roomId, userId);

        // when
        roomService.leaveRoom(roomId, userId);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(userId);
        assertTrue(myRooms.isEmpty());

        int count = roomDao.countParticipants(roomId);
        assertEquals(1, count);
    }
}
