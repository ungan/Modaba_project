package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.game.dto.LocationMessageDto;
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

@Slf4j
@Controller
@RequiredArgsConstructor
public class LocationController {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisGeoService redisGeoService;
    
    // 검거 성공 거리 기준 (미터)
    private static final double ARREST_DISTANCE_LIMIT = 5.0;

    @MessageMapping("/room/{roomId}/location")
    public void handleLocation(@DestinationVariable Long roomId, 
                               @Payload LocationMessageDto message,
                               Principal principal) { // @AuthenticationPrincipal 대신 Principal 사용
        
        String senderNickname = message.getSenderNickname();
        
        if (principal instanceof UsernamePasswordAuthenticationToken) {
            CurrentUser currentUser = (CurrentUser) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
            senderNickname = currentUser.nickname();
        }

        message.setSenderNickname(senderNickname);
        message.setRoomId(roomId);

        if (message.getType() == LocationMessageDto.MessageType.LOCATION) {
            // 1. 위치 업데이트
            redisGeoService.saveUserLocation(roomId, senderNickname, message.getLat(), message.getLng());
            
            // 2. 같은 방 구독자들에게 전파 (나 포함 or 나 제외는 프론트 처리)
            message.setType(LocationMessageDto.MessageType.LOCATION_UPDATE);
            messagingTemplate.convertAndSend("/sub/room/" + roomId + "/location", message);
            
        } else if (message.getType() == LocationMessageDto.MessageType.ARREST_REQUEST) {
            // 3. 검거 요청 처리
            handleArrestRequest(roomId, senderNickname, message);
        }
    }

    private void handleArrestRequest(Long roomId, String policeNickname, LocationMessageDto request) {
        String thiefNickname = request.getTargetNickname();
        
        // 거리 계산
        Double distance = redisGeoService.getDistance(roomId, policeNickname, thiefNickname);
        
        LocationMessageDto result = new LocationMessageDto();
        result.setType(LocationMessageDto.MessageType.ARREST_RESULT);
        result.setRoomId(roomId);
        result.setSenderNickname(policeNickname);
        result.setTargetNickname(thiefNickname);

        if (distance != null && distance <= ARREST_DISTANCE_LIMIT) {
            // 검거 성공
            result.setSuccess(true);
            result.setMessage(thiefNickname + "님을 검거했습니다! (거리: " + String.format("%.2f", distance) + "m)");
            log.info("ARREST SUCCESS: {} caught {} (dist: {}m)", policeNickname, thiefNickname, distance);
            
            // TODO: DB에 검거 상태 업데이트 및 로그 저장 (GamePlayService 호출)
            
        } else {
            // 검거 실패
            result.setSuccess(false);
            String msg = (distance == null) ? "상대방 위치를 찾을 수 없습니다." : "거리가 너무 멉니다. (거리: " + String.format("%.2f", distance) + "m)";
            result.setMessage(msg);
            log.info("ARREST FAIL: {} failed to catch {} (dist: {}m)", policeNickname, thiefNickname, distance);
        }

        // 결과 전송 (모두에게 알림)
        messagingTemplate.convertAndSend("/sub/room/" + roomId + "/location", result);
    }
}