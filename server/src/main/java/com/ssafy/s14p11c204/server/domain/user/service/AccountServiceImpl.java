package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.dto.ProfileSimpleResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileUpdateRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.PwUpdateRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    @Override
    public ProfileSimpleResponse getProfile(Long userId) {
        // TODO: 실제 유저 정보 조회 로직 구현
        log.warn("getProfile for userId {} is not yet implemented.", userId);
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        // TODO: 실제 프로필 업데이트 로직 구현 (닉네임 중복 체크 등)
        log.warn("updateProfile for userId {} is not yet implemented.", userId);
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void updatePassword(Long userId, PwUpdateRequest request) {
        // TODO: 실제 비밀번호 변경 로직 구현 (현재 비밀번호 확인, 새 비밀번호 암호화 등)
        log.warn("updatePassword for userId {} is not yet implemented.", userId);
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void withdraw(Long userId) {
        // TODO: 실제 회원 탈퇴 로직 구현 (soft delete 혹은 hard delete, 연관 데이터 처리)
        log.warn("withdraw for userId {} is not yet implemented.", userId);
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
