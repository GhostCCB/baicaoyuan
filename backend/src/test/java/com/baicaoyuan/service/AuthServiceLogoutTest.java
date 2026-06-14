package com.baicaoyuan.service;

import com.baicaoyuan.security.JwtUtil;
import com.baicaoyuan.security.TokenBlacklistService;
import com.baicaoyuan.service.impl.AuthServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceLogoutTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private HttpServletRequest request;

    @Test
    void logoutRevokesCurrentBearerTokenForTheRemainingTokenLifetime() {
        AuthServiceImpl authService = new AuthServiceImpl();
        ReflectionTestUtils.setField(authService, "jwtUtil", jwtUtil);
        ReflectionTestUtils.setField(authService, "tokenBlacklistService", tokenBlacklistService);
        ReflectionTestUtils.setField(authService, "request", request);
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        when(jwtUtil.getRemainingMillis("token")).thenReturn(60_000L);

        authService.logout();

        verify(tokenBlacklistService).blacklist("token", 60_000L);
    }

    @Test
    void logoutWithoutBearerTokenDoesNotCreateBlacklistEntry() {
        AuthServiceImpl authService = new AuthServiceImpl();
        ReflectionTestUtils.setField(authService, "jwtUtil", jwtUtil);
        ReflectionTestUtils.setField(authService, "tokenBlacklistService", tokenBlacklistService);
        ReflectionTestUtils.setField(authService, "request", request);
        when(request.getHeader("Authorization")).thenReturn(null);

        authService.logout();

        verify(tokenBlacklistService, never()).blacklist(anyString(), anyLong());
    }
}
