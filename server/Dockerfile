# 1) Java 25 런타임이 포함된 베이스 이미지 사용
FROM eclipse-temurin:25-jre-alpine

# 2) 컨테이너 내 작업 디렉토리
WORKDIR /app

# 3) 빌드된 jar 파일을 이미지 안으로 복사
COPY app.jar app.jar

# 4) Spring 기본 포트
EXPOSE 8080

# 5) 애플리케이션 실행 명령
ENTRYPOINT ["java", "-jar", "app.jar"]
