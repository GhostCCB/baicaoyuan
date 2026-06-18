package com.baicaoyuan.config;

import com.baicaoyuan.common.ErrorCode;
import com.baicaoyuan.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityConfigTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void writesUnauthorizedResponseWithUnifiedErrorCode() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        SecurityConfig.writeErrorResponse(objectMapper, response, ErrorCode.UNAUTHORIZED);

        assertEquals(401, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        Result<?> body = objectMapper.readValue(response.getContentAsString(), Result.class);
        assertEquals("401", body.getCode());
        assertEquals("用户未登录", body.getMsg());
    }

    @Test
    void writesForbiddenResponseWithUnifiedErrorCode() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        SecurityConfig.writeErrorResponse(objectMapper, response, ErrorCode.FORBIDDEN);

        assertEquals(403, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        Result<?> body = objectMapper.readValue(response.getContentAsString(), Result.class);
        assertEquals("403", body.getCode());
        assertEquals("无权执行该操作", body.getMsg());
    }
}
