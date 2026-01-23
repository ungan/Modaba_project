package com.ssafy.s14p11c204.server.domain.social.service;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.social.mapper.FriendMapper;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
class FriendServiceImpl implements FriendService {
    private final FriendMapper friendMapper;

    @Override
    public void sendRequest(long id, long userId) {
        friendMapper.showRelation(userId, id).ifPresentOrElse(
                relation -> {
                    switch (relation.status()) {
                        case PENDING -> this.updateRelation(id, userId, Friendship.Status.ACCEPTED);
                        case ACCEPTED -> friendMapper.upsert(id, userId, Friendship.Status.ACCEPTED);
                        // case REJECTED : do nothing
                    }
                },
                () -> friendMapper.upsert(id, userId, Friendship.Status.PENDING)
        );
    }

    @Transactional(readOnly = true)
    public Friendship showRelation(long id, long userId) {
        return friendMapper.showRelation(id, userId).orElseThrow(() -> new IllegalArgumentException("해당 친구 관계가 없습니다."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileSimpleResponse> showRelations(long id, Friendship.@NotNull Status status) {
        return Collections.unmodifiableList(switch (status) {
            case PENDING -> friendMapper.findPending(id);
            case ACCEPTED -> friendMapper.findFriends(id);
            case REJECTED -> friendMapper.findBlocked(id);
        });
    }

    @Override
    public void updateRelation(long id, long userId, Friendship.@NotNull Status status) {
        switch (status) {
            case ACCEPTED -> {
                friendMapper.upsert(id, userId, Friendship.Status.ACCEPTED);
                friendMapper.upsert(userId, id, Friendship.Status.ACCEPTED);
            }
            case PENDING -> friendMapper.delete(id, userId); // 친구 요청 방치 & 친구 삭제
            case REJECTED -> {
                friendMapper.upsert(id, userId, Friendship.Status.REJECTED);
                friendMapper.delete(userId, id); // 그런데 그냥 친구였던 적 없이 차단하는 것도 멀쩡해야됨
            }
        }
    }
}
