package com.ssafy.s14p11c204.server.domain.user.api;

import com.ssafy.s14p11c204.server.domain.user.dto.*;
import com.ssafy.s14p11c204.server.domain.user.service.AuthService;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/v0/auth")
@Tag(name = "AuthController", description = "가입된 사용자의 인증을 위한 API")
@RestController
class AuthControllerV0 {
    private final AuthService authService;

    @PostMapping
    @Operation(summary = "회원가입")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "CREATED : 가입에 성공했습니다!"),
            @ApiResponse(responseCode = "409", description = "CONFLICT : 이미 가입된 이메일입니다."),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 잘못된 데이터가 들어왔습니다."),
    })
    ResponseEntity<?> signUp(@Valid @RequestBody SignupRequest signupRequest) {
        authService.signup(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "회원가입 완료"));
    }

    @PostMapping(value = "/log-in", consumes = "application/json")
    ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = authService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/log-out")
    @Operation(summary = "로그아웃", description = "서버의 리프레시 토큰을 삭제하고 인증을 해제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 로그아웃이 완료되었습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 잘못된 요청입니다.")
    })
    public ResponseEntity<Void> logOut(
            @RequestHeader("Authorization") String bearerToken,
            @Valid @RequestBody LogoutRequest logoutRequest // Body에서 RefreshToken 추출
    ) {
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String accessToken = bearerToken.substring(7);
            String refreshToken = logoutRequest.getRefreshToken();

            // Service에 두 토큰을 모두 넘겨 redist에서 토큰 삭제
            authService.logout(accessToken, refreshToken);
        }

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-pw")
    @Operation(summary = "비밀번호 초기화 메일 요청", description = "비밀번호 초기화 페이지 링크가 포함된 메일을 요청합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "ACCEPTED : 이메일을 보냈습니다? (아니더라도 비밀)"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 이메일 형식이 잘못됐습니다."),
    })
    ResponseEntity<Void> forgotPw(@Valid @RequestBody PwForgotRequest request) {
        // TODO 서비스 단 로직
        return ResponseEntity.accepted().build();
    }

    @PatchMapping("/reset-pw")
    @Operation(summary = "비밀번호 실제 초기화", description = "메일로 보낸 비밀번호 페이지에서 받은 비밀번호로 재설정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 비밀번호 재설정이 완료되었습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 비밀번호 형식이 잘못됐습니다."),
    })
    ResponseEntity<Void> resetPw(@Valid @RequestBody PwResetRequest request) {
        // TODO 서비스 단 로직
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reissue")
    @Operation(summary = "Access Token을 재발급받습니다.", description = "받은 Refresh Token이 정확한지 확인하고, 맞다면 현재 Refresh Token을 파기하고 새로운 Refresh Token과 Access Token을 발급해줍니다.")
    ResponseEntity<TokenReissueResponse> reissue(@RequestBody TokenReissueRequest request) {
        TokenReissueResponse response = new TokenReissueResponse("a", "b");
        // TODO 서비스 로직 필요
        return ResponseEntity.ok().body(response);
    }
}
