package com.ssafy.s14p11c204.server.domain.user.api;

import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.dto.*;
import com.ssafy.s14p11c204.server.domain.user.service.AuthService;
import com.ssafy.s14p11c204.server.domain.user.service.KakaoApiService;
import com.ssafy.s14p11c204.server.domain.user.service.OauthService;
import com.ssafy.s14p11c204.server.domain.user.dto.*;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@RequiredArgsConstructor
@RequestMapping("/api/v0/oauth")
@Tag(name = "OauthController", description = "Oauth 인증 컨트롤러")
@RestController
@Slf4j
class OauthControllerV0 {
    private final KakaoApiService kakaoApiService;

    @GetMapping("/kakao/authorize")
    public RedirectView authorize(@RequestParam(required = false) String scope) {
        String authUrl = kakaoApiService.getAuthUrl(scope);
        System.out.println(authUrl);
        return new RedirectView(authUrl);
    }

    // @GetMapping("/redirect")
    // public RedirectView handleRedirect(@RequestParam String code) {
    // boolean isSuccess = kakaoApiService.handleAuthorizationCallback(code);
    // return new RedirectView("/index.html?login=" + (isSuccess ? "success" :
    // "error"));
    // }

    @GetMapping("/kakao/redirect")
    public ResponseEntity<?> handleRedirect(@RequestParam String code) {
        try {

            KakaoTokenResponse tokenResponse = kakaoApiService.getToken(code);
            if (tokenResponse != null) {
                kakaoApiService.loginOrSignup(tokenResponse);
            } else { // 카카오에 가입되어 있지 않음.
                throw new RuntimeException("카카오에 가입되어 있지 않음");
            }

            System.out.println("카카오 로그인 성공!!!!!!!! KAKAO LOGIN SUCCESS!!!!==================================");
            return ResponseEntity.ok(tokenResponse);
        } catch (Exception e) {
            System.out.println("오류 발생!!!!!!!!!==================================");
            e.printStackTrace(); // 에러 로그 출력

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("에러 발생: " + e.getMessage()));
        }
    }

}
