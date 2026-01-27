package com.ssafy.s14p11c204.server.domain.game.api;

import com.ssafy.s14p11c204.server.domain.chat.service.RedisPublisher;
import com.ssafy.s14p11c204.server.domain.game.dto.UserLocationDto;
import com.ssafy.s14p11c204.server.domain.game.service.RedisGeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class LocationController {

    private final RedisPublisher redisPublisher;
    private final ChannelTopic locationTopic;
    private final RedisGeoService redisGeoService;

    @MessageMapping("/location/update")
    public void updateLocation(UserLocationDto location) {
        // 1. Redis Pub/Sub으로 위치 전파 (실시간 이동)
        redisPublisher.publish(locationTopic, location);

        // 2. Redis Geo에 위치 저장 (기록 및 거리 계산용)
        redisGeoService.saveUserLocation(location);
    }
}