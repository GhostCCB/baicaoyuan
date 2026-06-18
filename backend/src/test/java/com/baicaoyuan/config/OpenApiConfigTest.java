package com.baicaoyuan.config;

import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiConfigTest {

    @Test
    void exposesProjectInfoAndBearerJwtScheme() {
        var openApi = new OpenApiConfig().baicaoyuanOpenAPI();

        assertEquals("百草园养老管理系统 API", openApi.getInfo().getTitle());
        assertEquals("0.0.1", openApi.getInfo().getVersion());
        assertTrue(openApi.getInfo().getDescription().contains("AI赋能"));

        SecurityScheme scheme = openApi.getComponents()
                .getSecuritySchemes()
                .get(OpenApiConfig.BEARER_AUTH_SCHEME);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
        assertTrue(openApi.getSecurity().get(0).containsKey(OpenApiConfig.BEARER_AUTH_SCHEME));
    }
}
