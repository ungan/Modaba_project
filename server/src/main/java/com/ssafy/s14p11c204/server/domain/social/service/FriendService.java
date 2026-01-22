package com.ssafy.s14p11c204.server.domain.social.service;

import com.ssafy.s14p11c204.server.domain.social.Friendship;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public interface FriendService {
    void sendRequest(long id, long targetUserId);

    List<ProfileSimpleResponse> showRelations(long id, Friendship.@NotNull Status status);

    void updateRelation(long id, long userId, Friendship.@NotNull Status status);
}
