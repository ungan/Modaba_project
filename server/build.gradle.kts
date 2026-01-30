plugins {
    java
    id("org.springframework.boot") version "4.0.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.ssafy.s14p11c204"
version = "0.0.1-SNAPSHOT"
description = "server"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // === Web & Documentation (웹 개발 및 문서화) ===
    // 웹 애플리케이션 개발을 위한 REST API 및 MVC 기능 제공
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-web
    implementation("org.springframework.boot:spring-boot-starter-web")
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
    // Source: https://mvnrepository.com/artifact/org.springdoc/springdoc-openapi-starter-webmvc-ui
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.1")
    // Source: https://mvnrepository.com/artifact/io.swagger.core.v3/swagger-annotations
    implementation("io.swagger.core.v3:swagger-annotations:2.2.41")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin") // Kotlin 사용 시 권장
    // Redis를 사용 중이라면 이것도 확인
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    // === Security & Authentication (보안 및 인증) ===
    // 애플리케이션 보안 처리(인증 및 인가) 총괄 담당
    implementation("org.springframework.boot:spring-boot-starter-security")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")

    // JWT (JSON Web Token) 관련 라이브러리 추가
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

    // 외부 소셜 서비스(OAuth2) 연동을 통한 로그인 기능 제공
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-client")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-client-test")

    // === Database & Persistence (데이터 저장 및 영속성) ===
    // MyBatis: DB 쿼리문과 자바와의 분리를 담당하는 SQL 매퍼
    implementation("org.mybatis.spring.boot:mybatis-spring-boot-starter:4.0.1")
    testImplementation("org.mybatis.spring.boot:mybatis-spring-boot-starter-test:4.0.1")
    // PostgreSQL 데이터베이스와 애플리케이션 간의 통신을 담당하는 드라이버
    runtimeOnly("org.postgresql:postgresql")

    // === Data & Caching (데이터 처리 및 캐시) ===
    // 고성능 인메모리 저장소 Redis 연동 및 데이터 처리 담당
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    testImplementation("org.springframework.boot:spring-boot-starter-data-redis-test")
    // 데이터 유효성 검사(Bean Validation) 및 제약 조건 체크 담당
    implementation("org.springframework.boot:spring-boot-starter-validation")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")

    // === WebSocket (실시간 통신) ===
    implementation("org.springframework.boot:spring-boot-starter-websocket")

    // === Development & Utility (개발 편의 및 유틸리티) ===
    // Lombok: 컴파일 시 Getter/Setter 등 반복 코드를 자동 생성
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    // DevTools: 코드 수정 시 서버 자동 재시작 등 빠른 개발 환경 제공
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // === Testcontainers (독립적 테스트 인프라) ===
    // JUnit 5, AssertJ, Mockito 등 테스트에 필요한 핵심 라이브러리 모음
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
    // unit test 지원
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // 테스트 시 도커 컨테이너를 활용해 실제와 동일한 PostgreSQL 환경 구축
    testImplementation("org.testcontainers:postgresql:1.20.4")
    testImplementation("com.redis:testcontainers-redis:2.2.2") // For Redis integration tests
    // 테스트 컨테이너와 스프링 부트의 통합 테스트 지원
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    // JUnit 5 환경에서 테스트 컨테이너를 제어하기 위한 의존성
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")

        // === Web & Documentation (웹 개발 및 문서화) ===
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-webflux") // 추가
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs("-XX:+EnableDynamicAgentLoading", "-Xshare:off")
}


tasks.withType<JavaCompile> {
    options.compilerArgs.add("-parameters")
}

tasks.bootRun {
    jvmArgs = listOf("-Dfile.encoding=UTF-8", "-Dconsole.encoding=UTF-8")
}
