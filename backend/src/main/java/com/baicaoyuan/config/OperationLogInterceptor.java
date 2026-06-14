package com.baicaoyuan.config;

import com.baicaoyuan.entity.SystemOperationLog;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.SystemOperationLogMapper;
import com.baicaoyuan.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogInterceptor implements HandlerInterceptor {

    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final CurrentUserService currentUserService;
    private final SystemOperationLogMapper logMapper;

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception
    ) {
        if (READ_METHODS.contains(request.getMethod()) || request.getRequestURI().startsWith("/auth/")) {
            return;
        }

        try {
            User user = currentUserService.requireCurrentUser();
            SystemOperationLog operationLog = new SystemOperationLog();
            operationLog.setOperatorId(user.getId());
            operationLog.setUsername(user.getUsername());
            operationLog.setRole(user.getRole());
            operationLog.setCenterId(user.getCenterId());
            operationLog.setAction(request.getMethod());
            operationLog.setResourceType(getResourceType(request.getRequestURI()));
            operationLog.setResourceId(getResourceId(request.getRequestURI()));
            operationLog.setRequestMethod(request.getMethod());
            operationLog.setRequestPath(request.getRequestURI());
            operationLog.setResult(exception == null && response.getStatus() < 400 ? "success" : "failure");
            operationLog.setDescription(request.getMethod() + " " + request.getRequestURI());
            operationLog.setClientIp(request.getRemoteAddr());
            operationLog.setCreateTime(LocalDateTime.now());
            logMapper.insert(operationLog);
        } catch (Exception e) {
            log.warn("操作日志记录失败: {}", e.getMessage());
        }
    }

    private String getResourceType(String path) {
        String[] segments = path.split("/");
        if (segments.length > 2) {
            return segments[1] + "/" + segments[2];
        }
        return path;
    }

    private Long getResourceId(String path) {
        String[] segments = path.split("/");
        for (int i = segments.length - 1; i >= 0; i--) {
            if (segments[i].matches("\\d+")) {
                return Long.valueOf(segments[i]);
            }
        }
        return null;
    }
}
