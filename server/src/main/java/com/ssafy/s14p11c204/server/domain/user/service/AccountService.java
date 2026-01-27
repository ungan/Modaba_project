package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileUpdateRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.PwUpdateRequest;

public interface AccountService {
    ProfileSimpleResponse getProfile(Long userId);
    void updateProfile(Long userId, ProfileUpdateRequest request);
    void updatePassword(Long userId, PwUpdateRequest request); // Assuming a PwUpdateRequest DTO will be created
    void withdraw(Long userId);
}
