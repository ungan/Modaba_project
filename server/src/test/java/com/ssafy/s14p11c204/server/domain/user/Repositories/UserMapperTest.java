//package com.ssafy.s14p11c204.server.domain.user.Repositories;
//
//import com.ssafy.s14p11c204.server.domain.user.DefaultUsers;
//import com.ssafy.s14p11c204.server.domain.user.User;
//import com.ssafy.s14p11c204.server.domain.user.dto.CurrentUser;
//import com.ssafy.s14p11c204.server.global.util.IntegrationTestUtil;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Optional;
//
//import static com.ssafy.s14p11c204.server.domain.user.DefaultUsers.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@Transactional
//class UserMapperTest implements IntegrationTestUtil {
//
//    @Autowired
//    private UserMapper userMapper;
//
//    private User toDomain(CurrentUser currentUser) {
//        return User.builder()
//                .email(currentUser.email())
//                .id(currentUser.id())
//                .nickname(currentUser.nickname())
//                .password(currentUser.password())
//                .role(currentUser.role())
//                .imageLink(null)
//                .build();
//    }
//
//
//    @Test
//    @DisplayName("회원가입 및 이메일로 사용자 조회 테스트")
//    void signupAndFindByEmailTest() {
//        User user = User.builder()
//                .email(LARRY.email())
//                .password(LARRY.password())
//                .nickname(LARRY.nickname())
//                .build();
//
//        // 2. When: 회원가입 실행
//        userMapper.signup(user);
//
//        // 3. Then: 조회 및 검증
//        Optional<User> userMaybe = userMapper.findByEmail(LARRY.email());
//        assertTrue(userMaybe.isPresent());
//        User foundUser = userMaybe.get();
//        assertAll(
//                () -> assertEquals(LARRY.email(), foundUser.getEmail()),
//                () -> assertEquals(LARRY.nickname(), foundUser.getNickname()),
//                () -> assertEquals(User.Role.USER, foundUser.getRole()) // 비번은 여기서는 테스트 대상이 아님
//        );
//    }
//
//    @Test
//    @DisplayName("이메일 존재 여부 확인 테스트")
//    void existsByEmailTest() {
//        // 1. Given
//        String email = "exists@ssafy.com";
//        User user = User.builder()
//                .email(email)
//                .password("pass")
//                .nickname("tester")
//                .build();
//        userMapper.signup(user);
//
//        // 2. When
//        boolean exists = userMapper.existsByEmail(email);
//        boolean notExists = userMapper.existsByEmail("noname@ssafy.com");
//
//        // 3. Then
//        assertThat(exists).isTrue();
//        assertThat(notExists).isFalse();
//    }
//}
