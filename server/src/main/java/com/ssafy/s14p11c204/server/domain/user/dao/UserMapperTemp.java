package com.ssafy.s14p11c204.server.domain.user.dao;

import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileDetailResponse;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface UserMapperTemp {

    Optional<ProfileDetailResponse> selectDetailedProfile(Long userId);

    Optional<CurrentUser> selectCurrentUserById(Long userId);

    Optional<CurrentUser> selectCurrentUserByEmail(String email);

    int updateProfile(long userId, String nickname, String imageUrl);

    int updatePassword(long userId, String newPassword);

}
