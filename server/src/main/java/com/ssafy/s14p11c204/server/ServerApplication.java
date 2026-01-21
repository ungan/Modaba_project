package com.ssafy.s14p11c204.server;

import io.github.cdimascio.dotenv.Dotenv; // 라이브러리 import

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv; // 라이브러리 import

@SpringBootApplication
@MapperScan("com.ssafy.s14p11c204.server.domain.user.Repositories")
public class ServerApplication {
    // 클래스가 로딩될 때 딱 한 번 실행되는 static 블록
    // main 메서드보다 먼저 실행되어 환경 변수를 채워줍니다.
    static {
        try {
            Dotenv.configure().ignoreIfMissing().load().entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
            });
        } catch (Exception e) {
            // .env 파일이 없어도 서버는 켜지도록 예외 무시 (선택사항)
        }
    }

    // 클래스가 로딩될 때 딱 한 번 실행되는 static 블록
    // main 메서드보다 먼저 실행되어 환경 변수를 채워줍니다.
    static {
        try {
            Dotenv.configure().ignoreIfMissing().load().entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
            });
        } catch (Exception e) {
            // .env 파일이 없어도 서버는 켜지도록 예외 무시 (선택사항)
        }
    }

    // 클래스가 로딩될 때 딱 한 번 실행되는 static 블록
    // main 메서드보다 먼저 실행되어 환경 변수를 채워줍니다.
    static {
        try {
            Dotenv.configure().ignoreIfMissing().load().entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
            });
        } catch (Exception e) {
            // .env 파일이 없어도 서버는 켜지도록 예외 무시 (선택사항)
        }
    }

    public static void main(String[] args) {
        // 여기는 건드리지 않고 원래대로 유지!
        SpringApplication.run(ServerApplication.class, args);
    }

}