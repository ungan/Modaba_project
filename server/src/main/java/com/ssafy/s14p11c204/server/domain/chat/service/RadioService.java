package com.ssafy.s14p11c204.server.domain.chat.service;

import com.ssafy.s14p11c204.server.domain.chat.dto.VoiceMessageDto;
import com.ssafy.s14p11c204.server.domain.game.dao.GameMapper;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RadioService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final GameMapper gameMapper;

    // 무전 음성 데이터 처리
    public void processVoice(VoiceMessageDto voiceDto) {
        // 1. 발신자의 역할(팀) 조회 (DB 조회)
        PlayerRole role = gameMapper.findParticipantRole(voiceDto.getRoomId(), voiceDto.getSenderId());
        
        if (role != null) {
            voiceDto.setTeam(role.name());
        } else {
            // 역할이 없으면 전송하지 않음
            log.warn("Role not found for user {} in room {}", voiceDto.getSenderId(), voiceDto.getRoomId());
            return;
        }

        // 2. Redis 채널 결정 (radio:room:{roomId}:team:{team})
        String topicName = String.format("radio:room:%d:team:%s", voiceDto.getRoomId(), voiceDto.getTeam());
        
        // 3. Redis 발행
        redisTemplate.convertAndSend(topicName, voiceDto);
    }
}