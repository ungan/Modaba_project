package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.Repositories.UserMapper;
import com.ssafy.s14p11c204.server.domain.user.dao.UserMapperTemp;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileDetailResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.ProfileUpdateRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.PwUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional
public class AccountServiceImpl implements AccountService {
    private final UserMapper userMapper;
    private final UserMapperTemp userMapperTemp; // 컨플릭트 방지용 임시 매퍼 TODO MERGE
    private final PasswordEncoder passwordEncoder;

    @Override
    public ProfileDetailResponse getDetailedProfile(Long userId) {
        return userMapperTemp.selectDetailedProfile(userId).orElseThrow(NoSuchElementException::new);
    }

    @Override
    public void updateProfile(long userId, ProfileUpdateRequest request) {
        int affectedRows = userMapperTemp.updateProfile(userId, request.nickname(), request.imageUrl());
        if (affectedRows != 1) {
            throw new OptimisticLockingFailureException("알 수 없는 이유로 변경이 일어나지 않음");
        }
    }

    @Override
    public void updatePassword(long userId, PwUpdateRequest request) {
        CurrentUser user = userMapperTemp.selectCurrentUserById(userId).orElseThrow(NoSuchElementException::new);
        if (!passwordEncoder.matches(request.oldPass(), user.password())) {
            throw new IllegalArgumentException("현재 비밀번호가 불일치합니다.");
        }
        int affectedRows = userMapperTemp.updatePassword(userId, request.newPass());
        if (affectedRows != 1) {
            throw new OptimisticLockingFailureException("알 수 없는 이유로 변경이 일어나지 않음");
        }
    }

    @Override
    public void withdraw(long userId) {
        // TODO: 실제 회원 탈퇴 로직 구현 (soft delete 혹은 hard delete, 연관 데이터 처리)
        log.warn("withdraw for userId {} is not yet implemented.", userId);
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
