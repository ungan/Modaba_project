package com.ssafy.s14p11c204.server;

import io.github.cdimascio.dotenv.Dotenv;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// 👇 여기를 주목하세요! 두 가지 경로를 다 찾도록 설정했습니다.
@MapperScan({
        "com.ssafy.s14p11c204.server.domain.**.mapper",       // RoomMapper (새로 만든 것)
        "com.ssafy.s14p11c204.server.domain.**.Repositories"  // UserMapper (기존에 있던 것)
})
public class ServerApplication {

    static {
        try {
            Dotenv.configure().ignoreIfMissing().load().entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
            });
        } catch (Exception e) {
            // 무시
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}