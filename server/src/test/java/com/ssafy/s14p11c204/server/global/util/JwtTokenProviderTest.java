package com.ssafy.s14p11c204.server.global.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import com.ssafy.s14p11c204.server.domain.user.User.Role;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserDetailsService userDetailsService;

    // HS256 알고리즘을 위해 32바이트 이상의 비밀키가 필요합니다.
    private final String TEST_SECRET_KEY = "ssafy_project_secret_key_for_test_ensure_length_is_long_enough";
    private final long ACCESS_TOKEN_VALIDITY = 3600L; // 1시간
    private final long REFRESH_TOKEN_VALIDITY = 86400L; // 24시간

    @BeforeEach
    void setUp() {
        // @Value 어노테이션이 붙은 필드에 리플렉션으로 값을 주입합니다.
        ReflectionTestUtils.setField(jwtTokenProvider, "secretKeyPlain", TEST_SECRET_KEY);
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenValidityInSeconds", ACCESS_TOKEN_VALIDITY);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenValidityInSeconds", REFRESH_TOKEN_VALIDITY);

        // @PostConstruct가 단위 테스트에서는 자동 실행되지 않으므로 수동으로 초기화 메서드를 호출합니다.
        jwtTokenProvider.init();
    }

    @Test
    @DisplayName("Access Token 생성 및 유효성 검증 성공")
    void createAndValidateAccessToken() {
        // given
        long userId = 101230413;
        String userEmail = "testUser@ssafy.com";
        String nickName = "testNickname";
        String password = "1234";
        UserDetails userDetails = new CurrentUser(userId, userEmail, nickName, password, Role.USER);
        // when
        String token = jwtTokenProvider.createAccessToken(userDetails);

        // then
        assertThat(token).isNotNull();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();

        assertThat(jwtTokenProvider.getUsername(token)).isEqualTo(userEmail);

        assertThat(jwtTokenProvider.isAccessToken(token)).isTrue();
        assertThat(jwtTokenProvider.isRefreshToken(token)).isFalse();
    }

    @Test
    @DisplayName("Refresh Token 생성 및 타입 확인")
    void createRefreshToken() {
        // given
        long userId = 101230413;
        String userEmail = "testUser@ssafy.com";
        String nickName = "testNickname";
        String password = "1234";
        UserDetails userDetails = new CurrentUser(userId, userEmail, nickName, password, Role.USER);

        String token = jwtTokenProvider.createRefreshToken(userDetails);

        // then
        assertThat(token).isNotNull();
        assertThat(jwtTokenProvider.isRefreshToken(token)).isTrue();
        assertThat(jwtTokenProvider.isAccessToken(token)).isFalse();
    }

    @Test
    @DisplayName("토큰에서 Authentication 객체 조회 성공")
    void getAuthenticationSuccess() {
        // given
        long userId = 101230413;
        String userEmail = "testUser@ssafy.com";
        String nickName = "testNickname";
        String password = "1234";
        UserDetails userDetails = new CurrentUser(userId, userEmail, nickName, password, Role.USER);

        given(userDetailsService.loadUserByUsername(userEmail)).willReturn(userDetails);
        String token = jwtTokenProvider.createAccessToken(userDetails);

        // when
        Authentication authentication = jwtTokenProvider.getAuthentication(token);

        // then
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isEqualTo(userDetails);

        assertThat(authentication.getName()).isEqualTo(userEmail);
    }

    @Test
    @DisplayName("만료된 토큰 검증 실패")
    void validateExpiredToken() {
        // given
        String userEmail = "testUser@ssafy.com";
        // 과거 시간으로 만료된 토큰 강제 생성 (JwtTokenProvider 내부 로직 우회)
        Date now = new Date();
        Date past = new Date(now.getTime() - 1000); // 1초 전 만료
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET_KEY.getBytes(StandardCharsets.UTF_8));

        String expiredToken = Jwts.builder()
                .subject(userEmail)
                .issuedAt(now)
                .expiration(past)
                .signWith(key, Jwts.SIG.HS256)
                .compact();

        // when
        boolean isValid = jwtTokenProvider.validateToken(expiredToken);

        // then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("잘못된 시그니처 토큰 검증 실패")
    void validateInvalidSignatureToken() {
        // given
        // 다른 비밀키로 서명된 토큰 생성
        String otherKey = "different_secret_key_for_test_must_be_long_enough";
        SecretKey key = Keys.hmacShaKeyFor(otherKey.getBytes(StandardCharsets.UTF_8));

        String invalidToken = Jwts.builder()
                .subject("hacker")
                .signWith(key, Jwts.SIG.HS256)
                .compact();

        // when
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // then
        assertThat(isValid).isFalse();
    }
}