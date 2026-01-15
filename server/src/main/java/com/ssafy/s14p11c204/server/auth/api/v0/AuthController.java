package com.ssafy.s14p11c204.server.auth.api.v0;

import com.nimbusds.openid.connect.sdk.LogoutRequest;
import com.ssafy.s14p11c204.server.auth.dto.*;
import com.ssafy.s14p11c204.server.auth.service.AuthService;
import com.ssafy.s14p11c204.server.user.api.v0.AccountController;
import com.sun.security.auth.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v0/auth")
@Tag(name = "AuthController", description = "가입된 사용자의 인증을 위한 API")
public class AuthController {
    private final AuthService authService;

    @PostMapping
    @Operation(summary = "회원가입")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "CREATED : 가입에 성공했습니다!"),
            @ApiResponse(responseCode = "409", description = "CONFLICT : 이미 가입된 이메일입니다."),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 잘못된 데이터가 들어왔습니다."),
    })
    public ResponseEntity<Void> signUp(@Valid @RequestBody SignupRequest signupRequest) {
//        authService.signup(signupRequest);
        URI location = MvcUriComponentsBuilder
                .fromMethodName(AccountController.class, "getProfile")
                .build().toUri();
        return ResponseEntity.created(location).build();
    }

    @PostMapping("/log-in")
    @Operation(summary = "로그인")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK : 로그인에 성공했습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 값이 누락되어 왔습니다."),
            @ApiResponse(responseCode = "401", description = "UNAUTHORIZED : 아이디가 존재하지 않거나 비밀번호가 틀렸습니다."),
    })
    public ResponseEntity<LoginResponse> logIn(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = new LoginResponse(); //authService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }

    @DeleteMapping("/log-out")
    @Operation(summary = "로그아웃", description = "서버의 리프레시 토큰을 삭제하고 인증을 해제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 로그아웃이 완료되었습니다!"),
            //이미 로그아웃된 상태면 그냥 로그아웃된 셈 치고 401 에러를 뱉지 않습니다.
    })
    public ResponseEntity<Void> logOut(@RequestHeader("Authorization") String bearerToken, // 헤더에서 토큰 추출
                                       @Valid @RequestBody LogoutRequest logoutRequest // 리프레시 토큰은 바디로 받기
    ) {
        String accessToken = bearerToken.substring(7);
//        authService.logout(accessToken, logoutRequest);
        //TODO Service 단에서 비즈니스 로직 구현 필요
        // 1. Redis에서 Refresh Token 삭제 로직
        // 2. Access Token 블랙리스트 처리 (선택)
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-pw")
    @Operation(summary = "비밀번호 초기화 메일 요청", description = "비밀번호 초기화 페이지 링크가 포함된 메일을 요청합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "ACCEPTED : 이메일을 보냈습니다? (아니더라도 비밀)"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 이메일 형식이 잘못됐습니다."),
    })
    public ResponseEntity<Void> forgotPw(@Valid @RequestBody ForgotPwRequest forgotPwRequest) {
        //TODO 서비스 단 로직
        return ResponseEntity.accepted().build();
    }

    @PatchMapping("/reset-pw")
    @Operation(summary = "비밀번호 실제 초기화", description = "메일로 보낸 비밀번호 페이지에서 받은 비밀번호로 재설정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "NO CONTENT : 비밀번호 재설정이 완료되었습니다!"),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST : 비밀번호 형식이 잘못됐습니다."),
    })
    public ResponseEntity<Void> resetPw(@Valid @RequestBody ResetPwRequest resetPwRequest) {
        //TODO 서비스 단 로직
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "계정 연동 해제", description = "구글 연동을 해제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "계정에 정보가 없어서 연동 해제가 불가능합니다."),
            @ApiResponse(responseCode = "204", description = "연동 해제가 완료되었습니다!"),
            @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
    })
    public ResponseEntity<Void> withdraw(@AuthenticationPrincipal UserPrincipal userPrincipal) {
//        authService.withdraw(userPrincipal);
        //TODO Service 단에서 비즈니스 로직 구현 필요
        // 1. 구글 OAuth2 API 호출 (연동 해제 요청)
        // 2. DB에서 유저 데이터 삭제 (memberService 호출)
        return ResponseEntity.noContent().build();
    }
}
