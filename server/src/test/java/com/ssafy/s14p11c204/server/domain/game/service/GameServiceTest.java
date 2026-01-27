package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dao.GameMapper;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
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

class GameServiceTest implements IntegrationTestUtil {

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
    private Long hostId;

    @BeforeEach
    void setUp() {
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");

        for (int i = 1; i <= MAX_USER; i++) {
            roomService.createTestUser("user" + i + "@test.com", "유저" + i);
        }
        
        hostId = roomDao.findUserIdByEmail("user1@test.com");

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
        roomService.createRoom(request, hostId);
        roomId = request.getRoomId();
    }

    @Test
    @DisplayName("인원이 꽉 차면 게임 자동 시작 및 역할 배정")
    void autoStartGame() {
        // given
        Long user2Id = roomDao.findUserIdByEmail("user2@test.com");
        Long user3Id = roomDao.findUserIdByEmail("user3@test.com");
        Long user4Id = roomDao.findUserIdByEmail("user4@test.com");

        roomService.joinRoom(roomId, user2Id);
        roomService.joinRoom(roomId, user3Id);

        RoomResponseDto roomBefore = roomDao.findMyRooms(hostId).get(0);
        assertEquals(RoomStatus.WAITING, roomBefore.getStatus());

        // when
        roomService.joinRoom(roomId, user4Id);

        // then
        RoomResponseDto roomAfter = roomDao.findMyRooms(hostId).get(0);
        assertEquals(RoomStatus.PLAYING, roomAfter.getStatus());

        List<GameResultDto.PlayerResultDto> participants = gameMapper.findGameParticipants(roomId);
        assertEquals(MAX_USER, participants.size());
        
        long policeCount = participants.stream().filter(p -> p.getRole() == PlayerRole.POLICE).count();
        long thiefCount = participants.stream().filter(p -> p.getRole() == PlayerRole.THIEF).count();

        assertTrue(policeCount > 0);
        assertTrue(thiefCount > 0);
        assertEquals(MAX_USER, (int)(policeCount + thiefCount));
    }

    @Test
    @DisplayName("게임 종료 및 MMR 정산 테스트")
    void finishGameAndCalculateMmr() {
        // given
        roomService.joinRoom(roomId, roomDao.findUserIdByEmail("user2@test.com"));
        roomService.joinRoom(roomId, roomDao.findUserIdByEmail("user3@test.com"));
        roomService.joinRoom(roomId, roomDao.findUserIdByEmail("user4@test.com"));

        // when
        GameResultDto result = gameResultService.processGameResult(roomId, "POLICE");

        // then
        RoomResponseDto roomAfter = roomDao.findMyRooms(hostId).get(0);
        assertEquals(RoomStatus.FINISHED, roomAfter.getStatus());

        List<GameResultDto.PlayerResultDto> results = result.getPlayerResults();
        for (GameResultDto.PlayerResultDto player : results) {
            if (player.getRole() == PlayerRole.POLICE) {
                assertTrue(player.getNewMmr() > player.getOldMmr());
            } else {
                assertTrue(player.getNewMmr() <= player.getOldMmr());
            }
        }
    }
}
