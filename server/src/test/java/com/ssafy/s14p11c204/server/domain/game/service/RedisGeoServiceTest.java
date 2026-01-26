package com.ssafy.s14p11c204.server.domain.game.service;

import com.ssafy.s14p11c204.server.domain.game.dto.UserLocationDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RedisGeoServiceTest {

    @Autowired
    private RedisGeoService redisGeoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    @DisplayName("유저 위치 저장 및 조회 테스트")
    void saveAndGetLocation() {
        // given
        Long roomId = 999L;
        Integer userId = 100;
        double lat = 37.5665;
        double lng = 126.9780;

        UserLocationDto locationDto = UserLocationDto.builder()
                .roomId(roomId)
                .userId(userId)
                .lat(lat)
                .lng(lng)
                .timestamp(System.currentTimeMillis())
                .build();

        // when
        redisGeoService.saveUserLocation(locationDto);

        // then
        String key = "room:" + roomId + ":locations";
        List<Point> points = redisTemplate.opsForGeo().position(key, userId.toString());
        
        assertThat(points).hasSize(1);
        Point point = points.get(0);
        assertThat(point.getX()).isCloseTo(lng, org.assertj.core.data.Offset.offset(0.0001));
        assertThat(point.getY()).isCloseTo(lat, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    @DisplayName("두 유저 사이의 거리 계산 테스트")
    void calculateDistance() {
        // given
        Long roomId = 999L;
        
        // 유저 A (서울시청)
        UserLocationDto userA = UserLocationDto.builder()
                .roomId(roomId)
                .userId(1)
                .lat(37.5665)
                .lng(126.9780)
                .build();
        
        // 유저 B (광화문역, 약 600m 거리)
        UserLocationDto userB = UserLocationDto.builder()
                .roomId(roomId)
                .userId(2)
                .lat(37.5716)
                .lng(126.9768)
                .build();

        redisGeoService.saveUserLocation(userA);
        redisGeoService.saveUserLocation(userB);

        // when
        String key = "room:" + roomId + ":locations";
        // Metrics.METERS 대신 RedisGeoCommands.DistanceUnit.METERS 사용
        Distance distance = redisTemplate.opsForGeo().distance(key, "1", "2", RedisGeoCommands.DistanceUnit.METERS);

        // then
        assertThat(distance).isNotNull();
        System.out.println("Distance: " + distance.getValue() + " meters");
        
        // 대략 500m ~ 700m 사이인지 확인
        assertThat(distance.getValue()).isBetween(500.0, 700.0);
    }
}