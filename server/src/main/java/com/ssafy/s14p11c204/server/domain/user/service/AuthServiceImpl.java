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

import lombok.extern.slf4j.Slf4j;

import java.util.List;

import javax.management.RuntimeErrorException;

import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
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
        // 중복 체크 로직
        if (userMapper.existsByEmail(request.email())) {
            throw new IllegalStateException("이미 사용 중인 이메일입니다.");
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

        // 2. 비밀번호 비교
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        // 3. CurrentUser 생성
        UserDetails userDetails = new CurrentUser(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getPassword(),
                user.getRole());

        String accessToken;
        String refreshToken;

        // 4. 토큰 발급 단계 로그 및 예외 처리
        try {
            accessToken = jwtTokenProvider.createAccessToken(userDetails);
            refreshToken = jwtTokenProvider.createRefreshToken(userDetails);
        } catch (Exception e) {
            log.error("JWT 토큰 생성 중 오류 발생 - User: {}, Error: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("토큰 생성에 실패했습니다."); // ExceptionHandler가 500으로 처리
        }

        // 5. Redis 저장 단계 로그 및 예외 처리
        try {
            refreshTokenRepo.save(userDetails.getUsername(), refreshToken);
        } catch (Exception e) {
            log.error("Redis 리프레시 토큰 저장 실패 - User: {}, Error: {}", user.getEmail(), e.getMessage());
            // 인프라 담당자 판단: Redis 저장 실패를 치명적 오류로 볼지 결정
            // 여기서는 실패 시 로그만 남기고 일단 진행하거나, 다시 예외를 던질 수 있습니다.
            throw new RuntimeException("세션 저장소 연결 오류가 발생했습니다.");
        }

        return new LoginResponse(refreshToken, accessToken, user.getNickname());
    }

    @Transactional
    public void logout(String accessToken, String refreshToken) {
        // 1. Redis에 토큰이 있는지 확인
        String email = jwtTokenProvider.getUsername(refreshToken);
        System.out.println("테스트용=====================" + email);
        try {

            refreshTokenRepo.delete(email);

        }
        // 2. 토큰이 없는 경우
        catch (Exception ex) {
            log.warn("이미 로그아웃되었거나 존재하지 않는 리프레시 토큰");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 요청입니다.");
        }
    }

    @Override
    public TokenReissueResponse reissue(TokenReissueRequest request) {
        throw new UnsupportedOperationException("Unimplemented method 'reissue'");
    }

}