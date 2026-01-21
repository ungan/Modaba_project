package com.ssafy.s14p11c204.server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class) // 작성하신 Redis 설정을 가져옵니다.
class ServerApplicationTests {

    @Test
    void contextLoads() {
    }

}
