package com.ssafy.s14p11c204.server.domain.social;

import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 친구 관계 도메인 객체
 * @param id PK
 * @param fromUserId 친구 신청을 보낸 유저 ID
 * @param toUserId 친구 신청을 받은 유저 ID
 * @param status 관계 상태 (PENDING, ACCEPTED, REJECTED)
 * @param createdAt 신청 일시
 * @param updatedAt 상태 변경 일시 (스팸 방지 및 GC 기준점)
 */
@Builder
public record Friendship(
        Long id,
        Long fromUserId,
        Long toUserId,
        Status status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public enum Status{
        PENDING, // 대기중
        ACCEPTED, // 수락
        REJECTED, // 거절
    }
}
