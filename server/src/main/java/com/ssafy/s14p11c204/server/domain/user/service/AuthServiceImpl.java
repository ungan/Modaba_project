package com.ssafy.s14p11c204.server.domain.user.service;

import com.nimbusds.openid.connect.sdk.LogoutRequest;
import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.Repositories.RefreshTokenRepository;
import com.ssafy.s14p11c204.server.domain.user.Repositories.UserMapper;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.LoginRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.LoginResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.SignupRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.TokenReissueRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.TokenReissueResponse;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;

import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class AuthServiceImpl implements AuthService { // 👈 implements UserDetailsService 제거됨 (Good!)

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepo;

    // 1. 생성자에서 UserDetails 제거 (필요 없음)
    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider,
            RefreshTokenRepository refreshTokenRepo) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepo = refreshTokenRepo;
    }

    @Override
    public void signup(SignupRequest request) {
        if (userMapper.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        User user = User.builder()
                .email(request.email())
                .nickname(request.nickname())
                .password(passwordEncoder.encode(request.password()))
                .role(User.Role.USER)
                .build();

        userMapper.signup(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        // 1. 유저 조회
        User user = userMapper.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다."));

        // 2. 비밀번호 비교 (직접 수행)
        if (!passwordEncoder.matches(request.password(), user.password())) {
            throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        // 3. CurrentUser 생성 (수동 생성)
        UserDetails userDetails = new CurrentUser(
                user.id(),
                user.email(),
                user.nickname(),
                user.password(),
                user.role());

        // 4. 토큰 발급
        String accessToken = jwtTokenProvider.createAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.createRefreshToken(userDetails);

        // 5. Redis 저장
        refreshTokenRepo.save(userDetails.getUsername(), refreshToken);

        return new LoginResponse(accessToken, refreshToken, userDetails.getUsername());
    }

    @Override
    public void logout(String accessToken, LogoutRequest request) {
        throw new UnsupportedOperationException("Unimplemented method 'logout'");
    }

    @Override
    public TokenReissueResponse reissue(TokenReissueRequest request) {
        throw new UnsupportedOperationException("Unimplemented method 'reissue'");
    }

    // 2. loadUserByUsername 메서드 완전 삭제됨 (Good!)
}