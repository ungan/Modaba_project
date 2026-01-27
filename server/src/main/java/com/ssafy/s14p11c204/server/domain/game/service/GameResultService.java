package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.mapper.GameMapper;
import com.ssafy.s14p11c204.server.domain.user.dto.MmrHistoryDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameResultService {

    private final GameMapper gameMapper;
    private final RoomDao roomDao;

    @Transactional
    public GameResultDto processGameResult(Long roomId, String winnerTeam) {
        log.info("Processing game result for room {}. Winner: {}", roomId, winnerTeam);

        // 1. 참가자 정보 조회
        List<GameResultDto.PlayerResultDto> players = gameMapper.findGameParticipants(roomId);
        
        // 2. 평균 MMR 계산
        int totalMmr = players.stream().mapToInt(GameResultDto.PlayerResultDto::getOldMmr).sum();
        int avgMmr = players.isEmpty() ? 1000 : totalMmr / players.size();

        // 3. 각 플레이어별 MMR 변동 계산 및 업데이트
        for (GameResultDto.PlayerResultDto player : players) {
            int changeValue = calculateMmrChange(player, winnerTeam, avgMmr);
            int newMmr = Math.max(0, player.getOldMmr() + changeValue); // 0점 미만 방지

            // DTO 업데이트 (응답용) - 주석 해제
            player.setNewMmr(newMmr);
            player.setChangeValue(changeValue);

            // DB 업데이트
            gameMapper.updateUserMmr(player.getUserId(), newMmr);
            
            // 이력 저장
            MmrHistoryDto history = MmrHistoryDto.builder()
                    .userId(player.getUserId())
                    .changeValue(changeValue)
                    .finalMmr(newMmr)
                    .reason(player.isEscaped() ? "ESCAPE_PENALTY" : "GAME_RESULT")
                    .createdAt(LocalDateTime.now())
                    .build();
            gameMapper.insertMmrHistory(history);
        }

        // 4. 방 상태 변경 (FINISHED)
        roomDao.updateRoomStatus(roomId, "FINISHED");
        
        // 5. 게임 세션 정보 업데이트 (평균 MMR 등)
        gameMapper.updateGameSession(roomId, avgMmr, winnerTeam);

        return GameResultDto.builder()
                .roomId(roomId)
                .winnerTeam(winnerTeam)
                .playerResults(players)
                .build();
    }

    private int calculateMmrChange(GameResultDto.PlayerResultDto player, String winnerTeam, int avgMmr) {
        // 1. 탈주자 패널티 (-50)
        if (player.isEscaped()) {
            return -50;
        }

        // 2. 승패 여부 확인
        boolean isWinner = false;
        if ("POLICE".equals(winnerTeam) && player.getRole() == PlayerRole.POLICE) isWinner = true;
        if ("THIEF".equals(winnerTeam) && player.getRole() == PlayerRole.THIEF) isWinner = true;

        // 3. 기본 변동폭
        int baseK = 25;

        // 4. 승패에 따른 점수 계산 (간소화된 로직)
        if (isWinner) {
            return baseK; // 승리 시 +25
        } else {
            return -20;   // 패배 시 -20
        }
        
        // (심화) 상대 팀과의 MMR 차이에 따른 가중치 로직은 나중에 추가 가능
    }
}