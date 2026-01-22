package com.ssafy.s14p11c204.server.domain.social.mapper;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import com.ssafy.s14p11c204.server.global.util.IntegrationTestUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FriendMapperTest implements IntegrationTestUtil {

    @Autowired
    private FriendMapper friendMapper;

    @Test
    @DisplayName("upsert: 새로운 관계를 생성하거나 기존 상태를 업데이트해야 한다")
    void upsertTest() {
        // Given
        long from = 1L;
        long to = 2L;

        // When: 초기 생성 (PENDING)
        friendMapper.upsert(from, to, Friendship.Status.PENDING);
        Friendship first = friendMapper.showRelation(from, to);

        // Then: 생성 확인
        assertNotNull(first);
        assertEquals(Friendship.Status.PENDING, first.status());

        // When: 상태 업데이트 (ACCEPTED)
        friendMapper.upsert(from, to, Friendship.Status.ACCEPTED);
        Friendship second = friendMapper.showRelation(from, to);

        // Then: 업데이트 확인
        assertEquals(Friendship.Status.ACCEPTED, second.status());
    }

    @Test
    @DisplayName("findPending: 내가 차단한 유저의 신청은 목록에 나오지 않아야 한다 (필터링 검증)")
    void findPendingWithFilterTest() {
        // Given
        long myId = 1L;
        long hackerId = 999L; // 스팸 유저

        // 1. 스팸 유저가 나에게 친구 신청을 보냄
        friendMapper.upsert(hackerId, myId, Friendship.Status.PENDING);

        // 2. 내가 그 스팸 유저를 차단함
        friendMapper.upsert(myId, hackerId, Friendship.Status.REJECTED);

        // When
        List<ProfileSimpleResponse> pendingList = friendMapper.findPending(myId);

        // Then
        // NOT EXISTS 쿼리에 의해 목록이 비어있어야 함
        assertTrue(pendingList.isEmpty(), "차단한 사용자의 신청이 목록에 노출되면 안 됩니다.");
    }

    @Test
    @DisplayName("delete: 특정 방향의 관계를 정확히 삭제해야 한다")
    void deleteTest() {
        // Given
        long from = 1L;
        long to = 2L;
        friendMapper.upsert(from, to, Friendship.Status.ACCEPTED);

        // When
        friendMapper.delete(from, to);
        Friendship result = friendMapper.showRelation(from, to);

        // Then
        assertNull(result, "삭제 후 데이터는 null이어야 합니다.");
    }

    @Test
    @DisplayName("showRelation: 존재하지 않는 관계 조회 시 null을 반환해야 한다")
    void showRelationNullTest() {
        // When
        Friendship result = friendMapper.showRelation(12345L, 67890L);

        // Then
        assertNull(result);
    }

}