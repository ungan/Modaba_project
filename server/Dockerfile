# I will create a Dockerfile to build the Spring Boot application using Java 25.
# build stage
FROM gradle:jdk25 AS build
WORKDIR /app
COPY . .
RUN gradle bootJar

# package stage
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
