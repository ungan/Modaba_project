package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileDetailResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileUpdateRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.PwUpdateRequest;

public interface AccountService {
    User getDetailedProfile(String email);

    void updateProfile(String email, ProfileUpdateRequest request);

    void updatePassword(String email, PwUpdateRequest request); // Assuming a PwUpdateRequest DTO will be created

    void unregister(String email);
}
