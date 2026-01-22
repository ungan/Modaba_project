package com.ssafy.s14p11c204.server.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class SwaggerConfig {

    @Bean
    GroupedOpenApi authOpenApi() {
        String[] paths = {"/api/v0/auth/**"};
        return GroupedOpenApi.builder()
                .group("Auth API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    GroupedOpenApi accountOpenApi() {
        String[] paths = {"/api/v0/accounts/**"};
        return GroupedOpenApi.builder()
                .group("Account API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    GroupedOpenApi roomOpenApi() {
        String[] paths = {"/api/v0/rooms/**"};
        return GroupedOpenApi.builder()
                .group("Room API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    GroupedOpenApi gameOpenApi() {
        String[] paths = {"/api/v0/games/**"};
        return GroupedOpenApi.builder()
                .group("Game API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    GroupedOpenApi friendOpenApi() {
        String[] paths = {"/api/v0/friends/**"};
        return GroupedOpenApi.builder()
                .group("Friend API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    GroupedOpenApi regionOpenApi() {
        String[] paths = {"/api/v0/regions/**"};
        return GroupedOpenApi.builder()
                .group("Region API")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    OpenAPI openAPI() {
        Info info = new Info()
                .title("경도 프로젝트 API 명세서")
                .description("경도 프로젝트의 API 명세서입니다.")
                .version("v0");

        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name("Authorization");

        SecurityRequirement securityRequirement = new SecurityRequirement().addList("bearerAuth");

        return new OpenAPI()
                .components(new Components().addSecuritySchemes("bearerAuth", securityScheme))
                .info(info)
                .addSecurityItem(securityRequirement);
    }

}