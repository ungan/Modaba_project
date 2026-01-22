//package com.ssafy.s14p11c204.server.domain.user;
//import com.ssafy.s14p11c204.server.domain.user.Repositories.UserMapper;
//
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.transaction.annotation.Transactional;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@MybatisTest
//@ActiveProfiles("test")
//@Testcontainers
//@Transactional // 테스트 완료 후 데이터를 롤백하여 DB 상태를 유지합니다.
//class UserMapperTest {
//
//    @Autowired
//    private UserMapper userMapper;
//
//
//    @Test
//    @DisplayName("회원가입 및 이메일로 사용자 조회 테스트")
//    void signupAndFindByEmailTest() {
//        // 1. Given: 테스트용 사용자 객체 생성
//        String email = "test2@ssafy.com";
//        User user = User.builder()
//                .email(email)
//                .password("password123!")
//                .nickname("SSAFY수강생")
//                .build();
//
//        // 2. When: 회원가입 실행
//        userMapper.signup(user);
//
//        // 3. Then: 조회 및 검증
//        Optional<User> foundUser = userMapper.findByEmail(email);
//
//        assertThat(foundUser).isPresent();
//        assertThat(foundUser.get().getEmail()).isEqualTo(email);
//        assertThat(foundUser.get().getNickname()).isEqualTo("SSAFY수강생");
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
