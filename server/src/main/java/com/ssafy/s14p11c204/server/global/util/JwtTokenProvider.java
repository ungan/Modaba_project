package com.ssafy.s14p11c204.server.global.util;

import com.ssafy.s14p11c204.server.global.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class JwtTokenProvider {
    private final UserDetailsService userDetailsService;
    private final JwtProperties jwtProperties;

    private SecretKey secretKey;
    @PostConstruct
    protected void init() {
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(UserDetails userDetails) {
        CurrentUser currentUser = (CurrentUser) userDetails;
        String userName = currentUser.getUsername();
        long userId = currentUser.id();
        String nickName = currentUser.nickname();
        return createToken(userName, jwtProperties.accessTokenValidityInSeconds(),
                Map.of(
                        "type", "access",
                        "userId", userId,
                        "nickname", nickName // 닉네임 추가
                ));
    }

    public String createRefreshToken(UserDetails userDetails) {

        String userName = ((CurrentUser) userDetails).getUsername();
        return createToken(userName, jwtProperties.refreshTokenValidityInSeconds(), Map.of("type", "refresh"));
    }

    private String createToken(String userEmail, long validityInSeconds, Map<String, Object> additionalClaims) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInSeconds * 1000);

        return Jwts.builder()
                .subject(userEmail)
                .issuedAt(now)
                .expiration(validity)
                .claims(additionalClaims)
                .signWith(secretKey, Jwts.SIG.HS256)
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
                .verifyWith(this.secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
