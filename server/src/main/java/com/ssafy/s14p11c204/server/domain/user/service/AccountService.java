package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.dto.ProfileDetailResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileUpdateRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.PwUpdateRequest;

public interface AccountService {
    ProfileDetailResponse getDetailedProfile(Long userId);
    void updateProfile(long userId, ProfileUpdateRequest request);
    void updatePassword(long userId, PwUpdateRequest request); // Assuming a PwUpdateRequest DTO will be created
    void withdraw(long userId);
}
