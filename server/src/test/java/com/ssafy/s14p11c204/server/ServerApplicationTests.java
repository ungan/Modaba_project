package com.ssafy.s14p11c204.server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@Import(TestcontainersConfiguration.class) // 작성하신 Redis 설정을 가져옵니다.
@TestPropertySource(properties = {
        "JWT_SECRET=this_is_a_temporary_test_secret_key_at_least_32_chars_long",
        "jwt.secret=${JWT_SECRET}" // application.yml 구조에 맞춰 주입합니다.
})
class ServerApplicationTests {

    @Test
    void contextLoads() {
    }

}
