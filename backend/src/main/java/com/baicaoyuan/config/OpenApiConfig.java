package com.baicaoyuan.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI baicaoyuanOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("百草园养老管理系统 API")
                        .version("0.0.1")
                        .description("AI赋能的百草园社区老年人活动中心管理系统接口文档，覆盖家属、护工、老人、机构管理者和系统管理员角色。"))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME));
    }
}
