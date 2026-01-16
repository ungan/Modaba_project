package com.ssafy.s14p11c204.server.global.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig implements WebMvcConfigurer {
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v0/auth/**").permitAll() // 인증 관련은 모두 허용
                        .requestMatchers("/api/v0/account/**").authenticated() // 내 계정은 로그인 필수
                        .anyRequest().permitAll() // 나머지는 일단 다 열어두고 수리해 나갑시다.
                )
                .formLogin(AbstractHttpConfigurer::disable) // 그 지겨운 로그인 창 안 뜨게 하기
                ;
            //TODO 이거 그대로 냅두고 배포하면 큰일납니다 (김민재) 개발 완료되면 수리할것!!!
        return http.build();
    }

    @Bean PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

