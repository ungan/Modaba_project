package com.ssafy.s14p11c204.server.domain.user.service;

import com.nimbusds.openid.connect.sdk.LogoutRequest;
import com.ssafy.s14p11c204.server.domain.user.User;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoLoginResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.KakaoUserInfo;
import com.ssafy.s14p11c204.server.domain.user.dto.LoginRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.LoginResponse;
import com.ssafy.s14p11c204.server.domain.user.dto.SignupRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.TokenReissueRequest;
import com.ssafy.s14p11c204.server.domain.user.dto.TokenReissueResponse;

public interface OauthService {

    KakaoUserInfo getKakaoUserInfo(String accessToken);

    KakaoLoginResponse loginOrSignup(KakaoUserInfo kakaoUserInfo);
}
