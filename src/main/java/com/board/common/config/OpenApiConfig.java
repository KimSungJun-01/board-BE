package com.board.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Swagger에 Authorize 버튼을 만든다.
 * 버튼에 Access Token을 넣으면 이후 요청에 Authorization: Bearer {token} 헤더가 붙는다.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .components(new Components().addSecuritySchemes(BEARER_AUTH, bearerScheme))
                // 모든 API에 적용한다. 공개 API는 헤더가 있어도 결과가 같다
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
