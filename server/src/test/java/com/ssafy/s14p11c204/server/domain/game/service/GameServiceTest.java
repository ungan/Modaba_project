package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dao.GameMapper;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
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

@SpringBootTest
@Transactional
class GameServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private GameResultService gameResultService;

    @Autowired
    private RoomDao roomDao;

    @Autowired
    private GameMapper gameMapper;

    private Long roomId;
    private final int MAX_USER = 4;

    @BeforeEach
    void setUp() {
        // 0. 테스트용 지역 생성
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");

        // 1. 유저 4명 생성
        for (int i = 1; i <= MAX_USER; i++) {
            roomService.createTestUser("user" + i + "@test.com", "유저" + i);
        }

        // 2. 방 생성 (방장: 유저1)
        RoomRequestDto request = RoomRequestDto.builder()
                .title("게임 테스트 방")
                .roomType("KYUNGDO")
                .maxUser(MAX_USER)
                .appointmentTime(LocalDateTime.now().plusHours(1))
                .placeName("운동장")
                .targetLat(37.0)
                .targetLng(127.0)
                .regionId(960)
                .build();
        roomService.createRoom(request, "유저1");
        roomId = request.getRoomId();
    }

    @Test
    @DisplayName("인원이 꽉 차면 게임 자동 시작 및 역할 배정")
    void autoStartGame() {
        // given
        roomService.joinRoom(roomId, "유저2");
        roomService.joinRoom(roomId, "유저3");

        // 아직 시작 안 함
        RoomResponseDto roomBefore = roomService.findMyRooms("유저1").get(0);
        assertThat(roomBefore.getStatus()).isEqualTo(RoomStatus.WAITING); // ENUM 비교

        // when
        roomService.joinRoom(roomId, "유저4");

        // then
        RoomResponseDto roomAfter = roomService.findMyRooms("유저1").get(0);
        assertThat(roomAfter.getStatus()).isEqualTo(RoomStatus.PLAYING); // ENUM 비교

        List<GameResultDto.PlayerResultDto> participants = gameMapper.findGameParticipants(roomId);
        assertThat(participants).hasSize(MAX_USER);
        
        long policeCount = participants.stream().filter(p -> p.getRole() == PlayerRole.POLICE).count();
        long thiefCount = participants.stream().filter(p -> p.getRole() == PlayerRole.THIEF).count();

        assertThat(policeCount).isGreaterThan(0);
        assertThat(thiefCount).isGreaterThan(0);
        assertThat(policeCount + thiefCount).isEqualTo(MAX_USER);
    }

    @Test
    @DisplayName("게임 종료 및 MMR 정산 테스트")
    void finishGameAndCalculateMmr() {
        // given
        roomService.joinRoom(roomId, "유저2");
        roomService.joinRoom(roomId, "유저3");
        roomService.joinRoom(roomId, "유저4");

        // when
        GameResultDto result = gameResultService.processGameResult(roomId, "POLICE");

        // then
        RoomResponseDto roomAfter = roomService.findMyRooms("유저1").get(0);
        assertThat(roomAfter.getStatus()).isEqualTo(RoomStatus.FINISHED); // ENUM 비교

        List<GameResultDto.PlayerResultDto> results = result.getPlayerResults();
        for (GameResultDto.PlayerResultDto player : results) {
            assertThat(player.getNewMmr()).isNotNull();
            assertThat(player.getChangeValue()).isNotNull();
            
            if (player.getRole() == PlayerRole.POLICE) {
                assertThat(player.getNewMmr()).isGreaterThan(player.getOldMmr());
            } else {
                assertThat(player.getNewMmr()).isLessThanOrEqualTo(player.getOldMmr());
            }
        }
    }
}
