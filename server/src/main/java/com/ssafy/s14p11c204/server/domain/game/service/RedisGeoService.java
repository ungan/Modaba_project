package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.UserLocationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisGeoService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void saveUserLocation(UserLocationDto location) {
        String key = "room:" + location.getRoomId() + ":locations";
        // member를 "userId" 문자열로 저장
        redisTemplate.opsForGeo().add(key, new Point(location.getLng(), location.getLat()), location.getUserId().toString());
    }
    
    // 나중에 필요한 조회 메서드들 (예: 반경 검색) 추가 가능
}