package com.ssafy.s14p11c204.server.domain.game.dao;

import com.ssafy.s14p11c204.server.domain.game.dto.GameResultDto;
import com.ssafy.s14p11c204.server.domain.user.dto.MmrHistoryDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameMapper {
    // 게임 참가자 정보 조회 (MMR, 역할, 탈주 여부 등)
    List<GameResultDto.PlayerResultDto> findGameParticipants(@Param("roomId") Long roomId);

    // 유저 MMR 업데이트 (Integer -> Long으로 변경)
    void updateUserMmr(@Param("userId") Long userId, @Param("newMmr") Integer newMmr);

    // MMR 변동 이력 저장
    void insertMmrHistory(MmrHistoryDto historyDto);

    // 게임 세션 종료 (평균 MMR 저장 등)
    void updateGameSession(@Param("roomId") Long roomId, @Param("avgMmr") Integer avgMmr, @Param("winnerTeam") String winnerTeam);

    // 게임 세션 생성 (추가됨)
    void createGameSession(@Param("roomId") Long roomId);
}