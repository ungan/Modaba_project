package com.ssafy.s14p11c204.server.domain.user.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.user.Repositories.UserMapper;
import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoTokenResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoUserInfo;
import com.ssafy.s14p11c204.server.domain.user.dto.LoginResponse;

import io.jsonwebtoken.JwtException;

import com.ssafy.s14p11c204.server.domain.user.dto.KakaoUserInfo.KakaoAccount;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponentsBuilder;
import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.Repositories.RefreshTokenRepository;

@Slf4j
@Service
public class KakaoApiService {

    @Value("${kakao.client-id}")
    private String clientId;

    @Value("${kakao.client-secret}")
    private String clientSecret;

    @Value("${kakao.kauth-host}")
    private String kauthHost;

    @Value("${kakao.kapi-host}")
    private String kapiHost;

    @Value("${kakao.redirect-uri}")
    private String redirectUri;

    private final ObjectMapper objectMapper;
    private RestClient restClient; // final 제거
    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepo;

    // RestClient.Builder 제거
    public KakaoApiService(ObjectMapper objectMapper, UserMapper userMapper, JwtTokenProvider jwtTokenProvider,
            RefreshTokenRepository refreshTokenRepo) {
        this.objectMapper = objectMapper;
        this.userMapper = userMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepo = refreshTokenRepo;
    }

    // @PostConstruct로 RestClient 초기화
    @PostConstruct
    private void init() {
        this.restClient = RestClient.builder()
                .baseUrl(kapiHost)
                .build();
    }

    public String createDefaultMessage() {
        return "template_object={\"object_type\":\"text\",\"text\":\"Hello, world!\",\"link\":{\"web_url\":\"https://developers.kakao.com\",\"mobile_web_url\":\"https://developers.kakao.com\"}}";
    }

    private HttpSession getSession() {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        return attr.getRequest().getSession();
    }

    private void saveAccessToken(String accessToken) {
        getSession().setAttribute("access_token", accessToken);
    }

    private String getAccessToken() {
        return (String) getSession().getAttribute("access_token");
    }

    private void invalidateSession() {
        getSession().invalidate();
    }

    public KakaoUserInfo getUserProfile(String accessToken) {
        try {
            log.info("=== 카카오 사용자 정보 조회 시작 ===");
            log.info("Access Token: {}", accessToken);

            String response = call("GET", kapiHost + "/v2/user/me", accessToken);

            log.info("Response Body: {}", response); // 응답 내용 확인!

            if (response == null || response.trim().isEmpty()) {
                log.error("응답 body가 비어있습니다.");
                return null;
            }

            return objectMapper.readValue(response, KakaoUserInfo.class);
        } catch (Exception e) {
            log.error("카카오 사용자 정보 조회 실패", e);
            return null;
        }
    }

    private String call(String method, String url, String accessToken) {
        log.info("=== 카카오 API 호출 ===");
        log.info("Method: {}, URL: {}", method, url);

        try {
            RestClient.RequestBodySpec requestSpec = restClient.method(HttpMethod.valueOf(method))
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken);

            String response = requestSpec.retrieve()
                    .body(String.class);

            log.info("Response Body: {}", response);
            return response;

        } catch (RestClientResponseException e) {
            log.error("HTTP 에러 - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw e;
        } catch (Exception e) {
            log.error("API 호출 실패", e);
            throw e;
        }
    }

    // private String call(String method, String urlString, String body) throws
    // Exception {
    // RestClient.RequestBodySpec requestSpec =
    // restClient.method(HttpMethod.valueOf(method))
    // .uri(urlString)
    // .headers(headers -> headers.setBearerAuth(getAccessToken()));

    // if (body != null) {
    // requestSpec.contentType(MediaType.APPLICATION_FORM_URLENCODED)
    // .body(body);
    // }
    // try {
    // return requestSpec.retrieve()
    // .body(String.class);
    // } catch (RestClientResponseException e) {
    // String errorBody = e.getResponseBodyAsString();
    // System.out.println("Error Body: " + errorBody);
    // return errorBody;
    // }
    // }

    public String getAuthUrl(String scope) {
        String finalScope = "account_email";

        // 추가 scope가 있으면 결합
        if (scope != null && !scope.isEmpty()) {
            finalScope = scope + " " + finalScope;
        }
        return UriComponentsBuilder
                .fromUriString(kauthHost + "/oauth/authorize")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParamIfPresent("scope",
                        scope != null ? java.util.Optional.of(scope) : java.util.Optional.empty())
                .build()
                .toUriString();
    }

    public boolean handleAuthorizationCallback(String code) {
        try {
            KakaoTokenResponse tokenResponse = getToken(code);
            if (tokenResponse != null) {
                saveAccessToken(tokenResponse.getAccess_token());
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return false;
    }

    public KakaoTokenResponse getToken(String code) throws Exception {
        log.info("=== 카카오 토큰 요청 ===");

        // RestClient를 사용한 POST 요청
        String response = restClient.post()
                .uri(kauthHost + "/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("grant_type=authorization_code" +
                        "&client_id=" + clientId +
                        "&client_secret=" + clientSecret +
                        "&code=" + code)
                .retrieve()
                .body(String.class);

        log.info("Token Response: {}", response);
        return objectMapper.readValue(response, KakaoTokenResponse.class);
    }

    // public KakaoUserInfo getUserProfile(String kakao_accessToken) {
    // try {
    // String response = call("GET", kapiHost + "/v2/user/me", kakao_accessToken);
    // return objectMapper.readValue(response, KakaoUserInfo.class);
    // } catch (Exception e) {
    // e.printStackTrace();
    // return null;
    // }
    // }

    public ResponseEntity<?> getFriends() {
        try {
            String response = call("GET", kapiHost + "/v1/api/talk/friends", null);
            return ResponseEntity.ok(objectMapper.readValue(response, Object.class));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public ResponseEntity<?> sendMessage(String messageRequest) {
        try {
            String response = call("POST", kapiHost + "/v2/api/talk/memo/default/send", messageRequest);
            return ResponseEntity.ok(objectMapper.readValue(response, Object.class));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public ResponseEntity<?> sendMessageToFriend(String uuid, String messageRequest) {
        try {
            String response = call("POST",
                    kapiHost + "/v1/api/talk/friends/message/default/send?receiver_uuids=[" + uuid + "]",
                    messageRequest);
            return ResponseEntity.ok(objectMapper.readValue(response, Object.class));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public ResponseEntity<?> logout() {
        try {
            String response = call("POST", kapiHost + "/v1/user/logout", null);
            invalidateSession();
            return ResponseEntity.ok(objectMapper.readValue(response, Object.class));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public ResponseEntity<?> unlink() {
        try {
            String response = call("POST", kapiHost + "/v1/user/unlink", null);
            invalidateSession();
            return ResponseEntity.ok(objectMapper.readValue(response, Object.class));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public LoginResponse loginOrSignup(KakaoTokenResponse kakaoTokenResponse) {
        String kakao_accessToken = kakaoTokenResponse.getAccess_token();
        KakaoUserInfo kakaoUserInfo = getUserProfile(kakao_accessToken);
        if (kakaoUserInfo == null) {
            throw new IllegalArgumentException("카카오 사용자 정보를 가져올 수 없습니다.");
        }

        String email = kakaoUserInfo.getKakaoAccount().getEmail();
        User user = userMapper.findKakaoByEmail(email)
                .orElseGet(() -> createNewUser(kakaoUserInfo));

        return generateLoginResponse(user);
    }

    // 신규 회원 생성 메서드 분리
    private User createNewUser(KakaoUserInfo kakaoUserInfo) {
        String imageLink = kakaoUserInfo.getProfileImageUrl();
        User newUser = User.builder()
                .email(kakaoUserInfo.getEmail())
                .nickname(kakaoUserInfo.getNickname())
                .password(null)
                .role(User.Role.USER)
                .provider(User.Provider.KAKAO)
                .isActive(true)
                .imageLink(imageLink)
                .build();

        userMapper.signup(newUser);
        return newUser;
    }

    // 토큰 생성 및 응답 메서드 분리
    private LoginResponse generateLoginResponse(User user) {
        UserDetails userDetails = new CurrentUser(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getPassword(),
                user.getRole());

        String accessToken = createAccessTokenSafely(userDetails, user.getEmail());
        String refreshToken = createRefreshTokenSafely(userDetails, user.getEmail());
        saveRefreshTokenSafely(userDetails, refreshToken, user.getEmail());

        return new LoginResponse(refreshToken, accessToken, user.getNickname());
    }

    // 토큰 생성 메서드들 분리
    private String createAccessTokenSafely(UserDetails userDetails, String email) {
        try {
            return jwtTokenProvider.createAccessToken(userDetails);
        } catch (Exception e) {
            log.error("JWT 액세스 토큰 생성 실패 - User: {}, Error: {}", email, e.getMessage(), e);
            throw new JwtException("토큰 생성에 실패했습니다.", e);
        }
    }

    private String createRefreshTokenSafely(UserDetails userDetails, String email) {
        try {
            return jwtTokenProvider.createRefreshToken(userDetails);
        } catch (Exception e) {
            log.error("JWT 리프레시 토큰 생성 실패 - User: {}, Error: {}", email, e.getMessage(), e);
            throw new JwtException("토큰 생성에 실패했습니다.", e);
        }
    }

    private void saveRefreshTokenSafely(UserDetails userDetails, String refreshToken, String email) {
        try {
            refreshTokenRepo.save(userDetails.getUsername(), refreshToken);
        } catch (Exception e) {
            log.error("Redis 리프레시 토큰 저장 실패 - User: {}, Error: {}", email, e.getMessage(), e);
            throw new RedisSystemException("세션 저장소 연결 오류가 발생했습니다.", e);
        }
    }

}
