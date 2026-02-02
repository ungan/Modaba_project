package com.ssafy.s14p11c204.server.domain.game.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.game.dao.ActivityMapper;
import com.ssafy.s14p11c204.server.domain.game.dto.ActivityRecord;
import com.ssafy.s14p11c204.server.domain.game.dto.TrajectoryPoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ActivityMapper activityMapper;

    private static final String REDIS_KEY_PREFIX = "activity:";
    private static final long REDIS_TTL_HOURS = 2; // 게임 데이터는 2시간 후 자동 삭제

    @Override
    public void recordMovement(Long sessionId, Long userId, double lat, double lng) {
        String key = REDIS_KEY_PREFIX + sessionId + ":" + userId;
        long now = Instant.now().getEpochSecond();

        // 1. 이전 좌표 정보 가져오기 (속도 계산용) - Optional 활용
        double speed = Optional.ofNullable(redisTemplate.opsForList().range(key, -1, -1))
                .filter(list -> !list.isEmpty())
                .map(list -> objectMapper.convertValue(list.getFirst(), TrajectoryPoint.class))
                .map(last -> calculateSpeed(last.lat(), last.lng(), last.t(), lat, lng, now))
                .orElse(0.0);

        // 2. 현재 좌표 저장
        TrajectoryPoint current = new TrajectoryPoint(now, lat, lng, speed);
        redisTemplate.opsForList().rightPush(key, current);
        
        // 3. 만료 시간 설정 (메모리 관리)
        redisTemplate.expire(key, REDIS_TTL_HOURS, TimeUnit.HOURS);
    }

    @Override
    public void finalizeActivity(Long sessionId, Long userId) {
        String key = REDIS_KEY_PREFIX + sessionId + ":" + userId;
        
        // Redis 데이터를 Optional로 감싸서 처리
        Optional.ofNullable(redisTemplate.opsForList().range(key, 0, -1))
                .filter(list -> !list.isEmpty())
                .ifPresentOrElse(
                    rawData -> processAndSaveActivity(sessionId, userId, rawData, key),
                    () -> log.warn("활동 데이터가 없어 저장을 스킵합니다. Session: {}, User: {}", sessionId, userId)
                );
    }

    private void processAndSaveActivity(Long sessionId, Long userId, List<Object> rawData, String key) {
        // 1. 시계열 데이터 가공 및 통계 계산
        List<TrajectoryPoint> trajectory = rawData.stream()
                .map(obj -> objectMapper.convertValue(obj, TrajectoryPoint.class))
                .toList();

        double totalDistance = 0.0;
        double maxSpeed = 0.0;
        double sumSpeed = 0.0;

        for (int i = 0; i < trajectory.size(); i++) {
            TrajectoryPoint current = trajectory.get(i);
            maxSpeed = Math.max(maxSpeed, current.spd());
            sumSpeed += current.spd();

            if (i > 0) {
                TrajectoryPoint prev = trajectory.get(i - 1);
                totalDistance += calculateDistance(prev.lat(), prev.lng(), current.lat(), current.lng());
            }
        }

        double avgSpeed = trajectory.isEmpty() ? 0.0 : sumSpeed / trajectory.size();
        int activityScore = (int) (totalDistance * (1.0 + avgSpeed / 10.0));

        // 2. DB 저장
        try {
            String trajectoryJson = objectMapper.writeValueAsString(trajectory);
            ActivityRecord record = new ActivityRecord(
                null, sessionId, userId, trajectoryJson, 
                totalDistance, avgSpeed, maxSpeed, 
                trajectory.size(), activityScore, null
            );

            log.info("활동량 저장 시도: Session={}, User={}, Distance={}m, Score={}", 
                    sessionId, userId, String.format("%.2f", totalDistance), activityScore);
            
            activityMapper.insertActivity(record);
            redisTemplate.delete(key); // 저장 성공 시에만 삭제
            
        } catch (JsonProcessingException e) {
            log.error("Trajectory JSON 직렬화 실패", e);
        }
    }

    @Override
    public List<ActivityRecord> getUserActivities(Long userId) {
        return activityMapper.findByUserId(userId);
    }

    @Override
    public ActivityRecord getActivityDetail(Long sessionId, Long userId) {
        return activityMapper.findBySessionAndUser(sessionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 게임의 활동 기록을 찾을 수 없습니다. Session: " + sessionId));
    }

    /**
     * Haversine 공식을 사용한 두 좌표 사이의 거리 계산 (m)
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371e3; // 지구 반지름 (m)
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaPhi = Math.toRadians(lat2 - lat1);
        double deltaLambda = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2) +
                   Math.cos(phi1) * Math.cos(phi2) *
                   Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    /**
     * 두 좌표와 시간차를 이용한 속도 계산 (km/h)
     */
    private double calculateSpeed(double lat1, double lon1, long t1, double lat2, double lon2, long t2) {
        if (t1 == t2) return 0.0;
        double distanceMeters = calculateDistance(lat1, lon1, lat2, lon2);
        double timeSeconds = t2 - t1;
        
        // (m/s) -> (km/h) 변환: * 3.6
        return (distanceMeters / timeSeconds) * 3.6;
    }
}
