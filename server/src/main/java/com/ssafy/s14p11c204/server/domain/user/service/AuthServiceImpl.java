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

import io.jsonwebtoken.JwtException;
import org.springframework.data.redis.RedisSystemException;

import javax.management.RuntimeErrorException;

import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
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
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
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
            log.error("JWT 토큰 생성 중 오류 발생 - User: {}, Error: {}", user.getEmail(), e.getMessage(), e);
            throw new JwtException("토큰 생성에 실패했습니다.", e);
        }

        // 5. Redis 저장 단계 로그 및 예외 처리
        try {
            refreshTokenRepo.save(userDetails.getUsername(), refreshToken);
        } catch (Exception e) {
            log.error("Redis 리프레시 토큰 저장 실패 - User: {}, Error: {}", user.getEmail(), e.getMessage(), e);
            throw new RedisSystemException("세션 저장소 연결 오류가 발생했습니다.", e);
        }

        return new LoginResponse(refreshToken, accessToken, user.getNickname());
    }

    @Transactional
    public void logout(String refreshToken) {
        // 1. 토큰 유효성 검증 및 이메일 추출
        // 여기서 발생하는 예외(예: 토큰 만료)는 호출한 컨트롤러의 ExceptionHandler가 처리하게 됩니다.
        String email = jwtTokenProvider.getUsername(refreshToken);

        // 2. Redis에 해당 이메일로 저장된 리프레시 토큰이 있는지 확인
        if (refreshTokenRepo.hasKey(email)) {
            // 3. 있으면 삭제
            refreshTokenRepo.delete(email);
        } else {
            // 4. 없으면 이미 로그아웃된 상태로 간주하고 경고만 로깅
            log.warn("이미 로그아웃되었거나 만료된 리프레시 토큰에 대한 로그아웃 요청: {}", email);
        }
    }

    @Override
    public TokenReissueResponse reissue(TokenReissueRequest request) {
        throw new UnsupportedOperationException("Unimplemented method 'reissue'");
    }

}