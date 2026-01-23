package com.ssafy.s14p11c204.server.domain.social.mapper;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface FriendMapper {

    /**
     * 관계 생성 또는 상태 업데이트 (PENDING, ACCEPTED, REJECTED)
     */
    void upsert(@Param("fromUserId") long fromUserId,
                @Param("toUserId") long toUserId,
                @Param("status") Friendship.Status status);

    /**
     * 나와 상대의 관계 조회
     */
    Optional<Friendship> showRelation(long id, long userId);

    /**
     * 나에게 온 친구 신청 목록 조회
     */
    List<ProfileSimpleResponse> findPending(@Param("myId") long myId);

    /**
     * 친구 목록 조회
     */
    List<ProfileSimpleResponse> findFriends(@Param("myId") long myId);

    /**
     * 내가 차단한 유저 목록 조회
     */
    List<ProfileSimpleResponse> findBlocked(@Param("myId") long myId);

    /**
     * 특정 방향의 관계 삭제 (친구 끊기)
     */
    void delete(@Param("fromUserId") long fromUserId,
                @Param("toUserId") long toUserId);


}