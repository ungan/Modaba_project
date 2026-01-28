package com.ssafy.s14p11c204.server.domain.user.service;

import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.Repositories.RefreshTokenRepository;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoLoginResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoUserInfo;
import com.ssafy.s14p11c204.server.domain.user.Repositories.UserMapper;
import com.ssafy.s14p11c204.server.domain.user.User.Role;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Slf4j
@Service
public class OauthServiceImpl implements OauthService {

    private final RestClient restClient;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepo;

    // 카카오에서 지정한 공식 url. 절대 변경하면 안됨.
    private static final String KAKAO_USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";

    public OauthServiceImpl(
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            RefreshTokenRepository refreshTokenRepo) {
        this.restClient = RestClient.create(); // 직접 생성
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepo = refreshTokenRepo;
    }

    /**
     * 카카오 액세스 토큰으로 사용자 정보 조회
     * 
     * @param accessToken 카카오 액세스 토큰
     * @return 카카오 사용자 정보
     * @throws RuntimeException 카카오 API 호출 실패 시
     */
    @Override
    public KakaoUserInfo getKakaoUserInfo(String accessToken) {
        try {
            KakaoUserInfo kakaoUserInfo = restClient.get()
                    .uri(KAKAO_USER_INFO_URL)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                    .retrieve()
                    .onStatus(status -> status.value() == 401, (request, response) -> {
                        log.error("유효하지 않은 카카오 액세스 토큰");
                        System.out.println("Invalid Kakao access token. accessToken: " + accessToken);
                        throw new RuntimeException("유효하지 않은 카카오 액세스 토큰입니다.");
                    })
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        log.error("kakao api calling failure - 상태코드: {}", response.getStatusCode());
                        System.out.println("카카오 API 호출 실패");
                        throw new RuntimeException("카카오 사용자 정보 조회에 실패했습니다.");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        log.error("kakao server error - 상태코드: {}", response.getStatusCode());
                        System.out.println("카카오 서버 오류");
                        throw new RuntimeException("카카오 서버 오류가 발생했습니다.");
                    })
                    .body(KakaoUserInfo.class);

            if (kakaoUserInfo == null) {
                log.error("카카오 사용자 정보가 null입니다.");
                System.out.println("카카오 사용자 정보가 null입니다.");
                throw new RuntimeException("카카오 사용자 정보를 가져올 수 없습니다.");
            }

            log.info("카카오 사용자 정보 조회 성공 - ID: {}, Email: {}",
                    kakaoUserInfo.getId(), kakaoUserInfo.getEmail());
            System.out.println("카카오 사용자 정보 조회 성공 ");
            return kakaoUserInfo;

        } catch (Exception e) {
            log.error("카카오 사용자 정보 조회 중 예외 발생", e);
            System.out.println("카카오 사용자 정보 조회 중 예외 발생");
            throw new RuntimeException("카카오 API 호출 중 오류가 발생했습니다.", e);
        }
    }

    /**
     * 카카오 사용자 정보로 로그인 또는 회원가입 처리
     * 
     * @param kakaoUserInfo 카카오 사용자 정보
     * @return 로그인된 사용자 정보
     */
    @Override
    @Transactional
    public KakaoLoginResponse loginOrSignup(KakaoUserInfo kakaoUserInfo) {

        long kakaoId = kakaoUserInfo.getId();
        String email = kakaoUserInfo.getEmail();
        String nickname = kakaoUserInfo.getNickname();
        String imageLink = kakaoUserInfo.getProfileImageUrl();

        User user;
        // 1. 카카오 ID로 기존 사용자 조회
        Optional<User> existingUser = userMapper.findKakaoByEmail(email);

        if (existingUser.isPresent()) {
            // 2-1. 기존 사용자면 로그인
            user = existingUser.get();
            log.info("기존 사용자 로그인 - ID: {}, Email: {}", user.getId(), user.getEmail());

            // 프로필 정보 업데이트 (카카오에서 변경되었을 수 있음)
            if (!nickname.equals(user.getNickname()) ||
                    !imageLink.equals(user.getImageLink())) {
                user.setImageLink(imageLink);
                userMapper.update(user);
                log.info("사용자 프로필 정보 업데이트 - ID: {}", user.getId());
            }

        } else {
            // 2-2. 신규 사용자면 회원가입
            user = User.builder()
                    .email(email)
                    .nickname(nickname)
                    .role(Role.USER)
                    .imageLink(imageLink)
                    .build();

            userMapper.signup(user);
            log.info("신규 사용자 가입 완료 - ID: {}, Email: {}", user.getId(), user.getEmail());

        }

        // CurrentUser 생성
        UserDetails userDetails = new CurrentUser(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getPassword(),
                user.getRole());

        // 자체 JWT 토큰 발급
        String accessToken = jwtTokenProvider.createAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.createRefreshToken(userDetails);

        // refreshToken redis에 저장
        refreshTokenRepo.save(user.getEmail(), refreshToken);
        log.info("Refresh Token 저장 완료 - UserEmail: {}", user.getEmail());

        return KakaoLoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .build();

    }

}
