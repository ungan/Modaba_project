package com.ssafy.s14p11c204.server.global.util;

import com.ssafy.s14p11c204.server.global.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;

import java.time.Duration;
import java.util.Date;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class JwtTokenProvider {
    private final UserDetailsService userDetailsService;
    private final JwtProperties jwtProperties;

    public String createAccessToken(UserDetails userDetails) {
        CurrentUser currentUser = (CurrentUser) userDetails;
        String userName = currentUser.getUsername();
        long userId = currentUser.id();
        String nickName = currentUser.nickname();
        return createToken(userName, jwtProperties.getAccessTokenValidityInSeconds(),
                Map.of(
                        "type", "access",
                        "userId", userId,
                        "nickname", nickName // 닉네임 추가
                ));
    }

    public String createRefreshToken(UserDetails userDetails) {

        String userName = userDetails.getUsername();
        return createToken(userName, jwtProperties.getRefreshTokenValidityInSeconds(), Map.of("type", "refresh"));
    }

    private String createToken(String userEmail, Duration validityInSeconds, Map<String, Object> additionalClaims) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInSeconds.toMillis());

        return Jwts.builder()
                .subject(userEmail)
                .issuedAt(now)
                .expiration(validity)
                .claims(additionalClaims)
                .signWith(jwtProperties.getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }

    public String getUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String getTokenType(String token) {
        Claims claims = parseClaims(token);
        Object type = claims.get("type");
        return type != null ? type.toString() : null;
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAccessToken(String token) {
        return "access".equals(getTokenType(token));
    }

    public boolean isRefreshToken(String token) {
        return "refresh".equals(getTokenType(token));
    }

    public Authentication getAuthentication(String token) {
        String username = getUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtProperties.getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
