package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.RoomStatus;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dao.GameMapper;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.GameStartResponseDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomResponseDto;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomMapper;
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
    
    @Autowired
    private RoomMapper roomMapper;

    private Long roomId;
    private final int MAX_USER = 4;

    @BeforeEach
    void setUp() {
        // 0. 테스트용 지역 생성
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");

        // 1. 유저 5명 생성
        for (int i = 1; i <= MAX_USER + 1; i++) {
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

        RoomResponseDto roomBefore = roomService.findMyRooms("유저1").get(0);
        assertThat(roomBefore.getStatus()).isEqualTo(RoomStatus.WAITING);

        // when
        roomService.joinRoom(roomId, "유저4");

        // then
        RoomResponseDto roomAfter = roomService.findMyRooms("유저1").get(0);
        assertThat(roomAfter.getStatus()).isEqualTo(RoomStatus.PLAYING);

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
        roomService.joinRoom(roomId, "유저2");
        roomService.joinRoom(roomId, "유저3");
        roomService.joinRoom(roomId, "유저4");

        GameResultDto result = gameResultService.processGameResult(roomId, "POLICE");

        RoomResponseDto roomAfter = roomService.findMyRooms("유저1").get(0);
        assertThat(roomAfter.getStatus()).isEqualTo(RoomStatus.FINISHED);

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

    @Test
    @DisplayName("게임 시작 시 다른 방 자동 정리 및 방장 위임 테스트")
    void cleanupOtherRoomsOnStart() {
        // Given: 유저1이 다른 방(Room A, Room B)에도 참여 중인 상황
        
        // Room A: 유저1이 방장, 유저2가 참가자 (유저1이 나가면 유저2가 방장 되어야 함)
        RoomRequestDto roomA_Req = RoomRequestDto.builder()
                .title("Room A")
                .roomType("KYUNGDO")
                .maxUser(4)
                .regionId(960)
                .build();
        roomService.createRoom(roomA_Req, "유저1");
        Long roomA_Id = roomA_Req.getRoomId();
        roomService.joinRoom(roomA_Id, "유저2");

        // Room B: 유저2가 방장, 유저1이 참가자 (유저1이 나가면 그냥 인원만 줄어듦)
        RoomRequestDto roomB_Req = RoomRequestDto.builder()
                .title("Room B")
                .roomType("KYUNGDO")
                .maxUser(4)
                .regionId(960)
                .build();
        roomService.createRoom(roomB_Req, "유저2");
        Long roomB_Id = roomB_Req.getRoomId();
        roomService.joinRoom(roomB_Id, "유저1");

        // 현재 유저1은 roomId(본게임), roomA, roomB 총 3개 방에 참여 중
        List<RoomResponseDto> myRoomsBefore = roomService.findMyRooms("유저1");
        assertThat(myRoomsBefore).hasSize(3);

        // When: 본게임(roomId) 시작 
        // 유저2는 Room A, B에 남아있어야 하므로 본게임에는 참가시키지 않음 (유저 3,4,5 참가)
        roomService.joinRoom(roomId, "유저3");
        roomService.joinRoom(roomId, "유저4");
        roomService.joinRoom(roomId, "유저5"); // 여기서 startGame() 호출되면서 cleanup 실행

        // Then: 유저1의 상태 확인
        
        // 1. 유저1은 본게임(roomId)에만 남아있어야 함
        List<RoomResponseDto> myRoomsAfter = roomService.findMyRooms("유저1");
        assertThat(myRoomsAfter).hasSize(1);
        assertThat(myRoomsAfter.get(0).getRoomId()).isEqualTo(roomId);
        assertThat(myRoomsAfter.get(0).getStatus()).isEqualTo(RoomStatus.PLAYING);

        // 2. Room A 확인: 유저1이 나갔으므로 유저2가 방장이 되어야 함
        Long hostIdA = roomDao.findHostIdByRoomId(roomA_Id);
        Long user2Id = roomDao.findUserIdByNickname("유저2");
        assertThat(hostIdA).isEqualTo(user2Id);
        assertThat(roomDao.countParticipants(roomA_Id)).isEqualTo(1); // 유저2만 남음

        // 3. Room B 확인: 유저1만 나감 (방장은 여전히 유저2)
        Long hostIdB = roomDao.findHostIdByRoomId(roomB_Id);
        assertThat(hostIdB).isEqualTo(user2Id);
        assertThat(roomDao.countParticipants(roomB_Id)).isEqualTo(1); // 유저2만 남음
    }

    @Test
    @DisplayName("게임 시작 시 역할 정보 조회 테스트")
    void startGameWithRoleDistribution() {
        // given
        roomService.joinRoom(roomId, "유저2");
        roomService.joinRoom(roomId, "유저3");
        roomService.joinRoom(roomId, "유저4"); // 자동 시작

        // when
        // startGame 내부에서 findParticipantsWithNickname이 호출됨
        // 여기서는 쿼리가 잘 동작하는지 직접 호출해서 확인
        List<GameStartResponseDto.ParticipantInfo> participants = roomMapper.findParticipantsWithNickname(roomId);

        // then
        assertThat(participants).hasSize(MAX_USER);
        
        // 역할 배정 확인
        long policeCount = participants.stream().filter(p -> p.getRole() == PlayerRole.POLICE).count();
        long thiefCount = participants.stream().filter(p -> p.getRole() == PlayerRole.THIEF).count();
        
        assertThat(policeCount).isGreaterThan(0);
        assertThat(thiefCount).isGreaterThan(0);
        assertThat(policeCount + thiefCount).isEqualTo(MAX_USER);
        
        // 닉네임 확인
        assertThat(participants.get(0).getNickname()).isNotNull();
    }
}
