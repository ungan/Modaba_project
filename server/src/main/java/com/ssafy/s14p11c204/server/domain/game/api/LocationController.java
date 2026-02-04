package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dao.RoomMapper;
import com.ssafy.s14p11c204.server.domain.game.dto.LocationMessageDto;
import com.ssafy.s14p11c204.server.domain.game.dto.PlayerRole;
import com.ssafy.s14p11c204.server.domain.game.service.GameService;
import com.ssafy.s14p11c204.server.domain.game.service.RedisGeoService;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class LocationController {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisGeoService redisGeoService;
    private final GameService gameService;
    private final RoomMapper roomMapper;
    
    // 테스트를 위해 50.0m로 유지
    private static final double ARREST_DISTANCE_LIMIT = 50.0;

    @MessageMapping("/room/{roomId}/location")
    public void handleLocation(@DestinationVariable Long roomId, 
                               @Payload LocationMessageDto message,
                               Principal principal) {
        
        // [디버깅용 로그] 메서드 진입 확인
        log.info("LocationController received message for room {}: {}", roomId, message);

        String senderNickname = message.getSenderNickname();
        String senderEmail = null;
        
        if (principal instanceof UsernamePasswordAuthenticationToken auth) {
            CurrentUser currentUser = (CurrentUser) auth.getPrincipal();
            senderNickname = currentUser.nickname();
            senderEmail = currentUser.getUsername();
            log.info("Authenticated user: {}, Nickname: {}", senderEmail, senderNickname);
        } else {
            log.warn("Unauthenticated principal: {}", principal);
        }

        message.setSenderNickname(senderNickname);
        message.setRoomId(roomId);

        if (message.getType() == LocationMessageDto.MessageType.LOCATION) {
            redisGeoService.saveUserLocation(roomId, senderNickname, message.getLat(), message.getLng());
            
            PlayerRole senderRole = roomMapper.findUserRole(roomId, senderNickname);
            message.setRole(senderRole);
            message.setType(LocationMessageDto.MessageType.LOCATION_UPDATE);

            broadcastLocation(roomId, message, senderEmail);
            
        } else if (message.getType() == LocationMessageDto.MessageType.ARREST_REQUEST) {
            handleArrestRequest(roomId, senderNickname, message);
        } else if (message.getType() == LocationMessageDto.MessageType.UNLEASH_REQUEST) {
            // 탈옥 요청 처리
            gameService.handleUnleash(roomId, senderNickname);
        }
    }

    private void broadcastLocation(Long roomId, LocationMessageDto message, String senderEmail) {
        List<RoomMapper.ParticipantEmailInfo> participants = roomMapper.findParticipantsWithEmail(roomId);
        log.info("Broadcasting location to {} participants in room {}", participants.size(), roomId);
        
        for (RoomMapper.ParticipantEmailInfo p : participants) {
            boolean shouldSend = false;

            // 1. 본인인 경우
            if (senderEmail != null && p.email().equals(senderEmail)) { 
                 shouldSend = true; 
            }
            
            // 2. 같은 팀인 경우 (경찰-경찰, 도둑-도둑)
            if (p.role() == message.getRole()) {
                shouldSend = true;
            }

            // 3. 경찰이 도둑을 보는 경우 (선택 사항)
            if (p.role() == PlayerRole.POLICE && message.getRole() == PlayerRole.THIEF) {
                shouldSend = true; 
            }

            if (shouldSend) {
                String destination = "/sub/game/" + roomId + "/location";
                // 로그가 너무 많으면 주석 처리
                // log.info("Sending location to user: {}, destination: {}", p.email(), destination);
                messagingTemplate.convertAndSendToUser(p.email(), destination, message);
            }
        }
    }

    private void handleArrestRequest(Long roomId, String policeNickname, LocationMessageDto request) {
        String thiefNickname = request.getTargetNickname();
        Double distance = redisGeoService.getDistance(roomId, policeNickname, thiefNickname);
        
        log.info("Arrest request: Police={}, Thief={}, Distance={}", policeNickname, thiefNickname, distance);
        
        LocationMessageDto result = LocationMessageDto.builder()
                .type(LocationMessageDto.MessageType.ARREST_RESULT)
                .roomId(roomId)
                .senderNickname(policeNickname)
                .targetNickname(thiefNickname)
                .build();

        if (distance != null && distance <= ARREST_DISTANCE_LIMIT) {
            result.setSuccess(true);
            result.setMessage(thiefNickname + "님을 검거했습니다!");
            gameService.handleArrest(roomId, thiefNickname);
            
            // 남은 도둑 수 조회 및 설정
            int aliveThiefCount = gameService.getAliveThiefCount(roomId);
            result.setAliveThiefCount(aliveThiefCount);
            
            log.info("Arrest SUCCESS: {} caught {}. Alive thieves: {}", policeNickname, thiefNickname, aliveThiefCount);
            
        } else {
            result.setSuccess(false);
            result.setMessage("거리가 너무 멉니다. (현재 거리: " + (distance != null ? String.format("%.2f", distance) : "알 수 없음") + "m)");
            log.info("Arrest FAILED: Distance too far or unknown.");
        }

        List<RoomMapper.ParticipantEmailInfo> participants = roomMapper.findParticipantsWithEmail(roomId);
        for (RoomMapper.ParticipantEmailInfo p : participants) {
            messagingTemplate.convertAndSendToUser(p.email(), "/sub/game/" + roomId + "/location", result);
        }
        log.info("Sent arrest result to {} participants", participants.size());
    }
}
