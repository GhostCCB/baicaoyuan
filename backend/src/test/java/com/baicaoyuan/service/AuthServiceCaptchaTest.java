package com.baicaoyuan.service;

import com.baicaoyuan.dto.LoginDTO;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.service.impl.AuthServiceImpl;
import com.baicaoyuan.vo.CaptchaVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.AuthenticationManager;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceCaptchaTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void generateCaptchaReturnsImageAndStoresExpectedCode() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        CaptchaVO captcha = authService.generateCaptcha();

        assertNotNull(captcha.getCaptchaId());
        assertTrue(captcha.getImageBase64().startsWith("data:image/"));
        verify(valueOperations).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    @Test
    void validateCaptchaReturnsTrueAndDeletesMatchedCode() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("captcha:abc")).thenReturn("x7kd9");

        assertTrue(authService.validateCaptcha("abc", "X7KD9"));
        verify(redisTemplate).delete("captcha:abc");
    }

    @Test
    void validateCaptchaReturnsFalseForMissingOrWrongCode() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("captcha:abc")).thenReturn("x7kd9");

        assertFalse(authService.validateCaptcha("abc", "wrong"));
        assertFalse(authService.validateCaptcha("missing", "x7kd9"));
    }

    @Test
    void loginRejectsInvalidCaptchaBeforeAuthenticatingCredentials() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("captcha:bad-id")).thenReturn(null);

        LoginDTO dto = new LoginDTO();
        dto.setUsername("admin");
        dto.setPassword("admin123");
        dto.setCaptchaId("bad-id");
        dto.setCaptcha("oops");

        assertThrows(CustomerException.class, () -> authService.login(dto));
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void captchaValidationStillWorksWhenRedisIsUnavailable() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        AtomicReference<String> storedCode = new AtomicReference<>();
        doAnswer(invocation -> {
            storedCode.set(invocation.getArgument(1, String.class));
            throw new RedisConnectionFailureException("redis down");
        }).when(valueOperations).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
        when(valueOperations.get(anyString())).thenThrow(new RedisConnectionFailureException("redis down"));

        CaptchaVO captcha = authService.generateCaptcha();

        assertNotNull(storedCode.get());
        assertTrue(authService.validateCaptcha(captcha.getCaptchaId(), storedCode.get()));
        assertFalse(authService.validateCaptcha(captcha.getCaptchaId(), storedCode.get()));
    }
}
