package com.ssafy.s14p11c204.server.domain.social.service;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
class FriendServiceImpl implements FriendService {
    @Override
    public void sendRequest(long id, Long targetUserId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ProfileSimpleResponse> showFriends(long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void respondRequest(long id, long userId, Friendship.@NotNull Status status) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void cutTies(long id, long userId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ProfileSimpleResponse> showPending(long id) {
        return List.of();
    }
}
