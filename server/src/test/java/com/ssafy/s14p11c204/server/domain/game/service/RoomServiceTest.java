package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomDao roomDao;

    private String hostNickname = "테스트방장";
    private String userNickname = "테스트참가자";

    @BeforeEach
    void setUp() {
        // 테스트용 유저 생성
        roomService.createTestUser("host@test.com", hostNickname);
        roomService.createTestUser("user@test.com", userNickname);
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
                .regionId(960) // 용봉동
                .build();

        // when
        roomService.createRoom(request, hostNickname);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(hostNickname);
        assertThat(myRooms).hasSize(1);
        assertThat(myRooms.get(0).getTitle()).isEqualTo("테스트 방");
        assertThat(myRooms.get(0).getHostNickname()).isEqualTo(hostNickname);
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
        roomService.createRoom(request, hostNickname);
        Long roomId = request.getRoomId();

        // when
        roomService.joinRoom(roomId, userNickname);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(userNickname);
        assertThat(myRooms).hasSize(1);
        assertThat(myRooms.get(0).getRoomId()).isEqualTo(roomId);
        
        int count = roomDao.countParticipants(roomId);
        assertThat(count).isEqualTo(2); // 방장 + 참가자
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
        roomService.createRoom(request, hostNickname);
        Long roomId = request.getRoomId();

        // when & then
        // 방장은 이미 참가 상태이므로 다시 참가하면 예외 발생
        assertThatThrownBy(() -> roomService.joinRoom(roomId, hostNickname))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("이미 참가 중인 방입니다.");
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
        roomService.createRoom(request, hostNickname);
        Long roomId = request.getRoomId();
        roomService.joinRoom(roomId, userNickname);

        // when
        roomService.leaveRoom(roomId, userNickname);

        // then
        List<RoomResponseDto> myRooms = roomService.findMyRooms(userNickname);
        assertThat(myRooms).isEmpty();

        int count = roomDao.countParticipants(roomId);
        assertThat(count).isEqualTo(1); // 방장만 남음
    }
}