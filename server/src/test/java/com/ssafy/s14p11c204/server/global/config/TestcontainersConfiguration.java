package com.ssafy.s14p11c204.server.global.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {
    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redisContainer() {
        return new GenericContainer<>(DockerImageName.parse("redis:7-alpine")).withExposedPorts(6379);
    }

    @Bean
    @ServiceConnection(name = "postgres")
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgis/postgis:17-3.5-alpine")
                .asCompatibleSubstituteFor("postgres"))
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test")
                // 컨테이너 내부의 초기화 디렉토리에 파일 복사 (Postgres 표준 방식)
                .withCopyFileToContainer(
                        MountableFile.forClasspathResource("database/schema.sql"),
                        "/docker-entrypoint-initdb.d/1-schema.sql"
                )
                .withCopyFileToContainer(
                        MountableFile.forClasspathResource("database/data.sql"),
                        "/docker-entrypoint-initdb.d/2-data.sql"
                );
    }
}
