package com.baicaoyuan.exception;

import com.baicaoyuan.common.ErrorCode;
import com.baicaoyuan.common.Result;
import com.baicaoyuan.controller.AuthController;
import com.baicaoyuan.dto.LoginDTO;
import com.baicaoyuan.dto.PageDTO;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void customerErrorUsesExplicitErrorCode() {
        var response = handler.customerError(new CustomerException(ErrorCode.RESOURCE_NOT_FOUND, "老人不存在"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("404", response.getBody().getCode());
        assertEquals("老人不存在", response.getBody().getMsg());
    }

    @Test
    void customerErrorDefaultsToBadRequestForBusinessValidation() {
        var response = handler.customerError(new CustomerException("活动名额已满"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("400", response.getBody().getCode());
        assertEquals("活动名额已满", response.getBody().getMsg());
    }

    @Test
    void validationErrorReturnsStableFieldMap() throws Exception {
        Method method = AuthController.class.getMethod("login", LoginDTO.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new LoginDTO(), "loginDTO");
        bindingResult.addError(new FieldError("loginDTO", "username", "请输入用户名"));
        bindingResult.addError(new FieldError("loginDTO", "password", "请输入密码"));

        var response = handler.validationError(new MethodArgumentNotValidException(parameter, bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Result<Map<String, String>> body = response.getBody();
        assertNotNull(body);
        assertEquals("400", body.getCode());
        assertEquals("请求参数不合法", body.getMsg());
        assertEquals(Map.of(
                "username", "请输入用户名",
                "password", "请输入密码"
        ), body.getData());
    }

    @Test
    void bindErrorReturnsStableFieldMapForQueryParameters() {
        BindException bindException = new BindException(new PageDTO(), "pageDTO");
        bindException.addError(new FieldError("pageDTO", "current", "页码必须大于等于1"));

        var response = handler.bindError(bindException);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Result<Map<String, String>> body = response.getBody();
        assertNotNull(body);
        assertEquals("400", body.getCode());
        assertEquals("请求参数不合法", body.getMsg());
        assertEquals(Map.of("current", "页码必须大于等于1"), body.getData());
    }
}
