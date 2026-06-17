package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.entity.SystemOperationLog;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.SystemConfigMapper;
import com.baicaoyuan.mapper.SystemOperationLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.SystemOperationsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemOperationsServiceImpl implements SystemOperationsService {

    private final ActivityCenterMapper centerMapper;
    private final UserMapper userMapper;
    private final ElderlyMapper elderlyMapper;
    private final ActivityMapper activityMapper;
    private final HealthAlertMapper alertMapper;
    private final SystemOperationLogMapper logMapper;
    private final SystemConfigMapper configMapper;
    private final JdbcTemplate jdbcTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("centerCount", centerMapper.selectCount(null));
        result.put("activeCenterCount", centerMapper.selectCount(
                new LambdaQueryWrapper<ActivityCenter>().eq(ActivityCenter::getStatus, "active")
        ));
        result.put("userCount", userMapper.selectCount(null));
        result.put("residentCount", elderlyMapper.selectCount(null));
        result.put("caregiverCount", userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRole, RoleConstants.CAREGIVER)
        ));
        result.put("activityCount", activityMapper.selectCount(null));
        result.put("pendingAlertCount", alertMapper.selectCount(
                new LambdaQueryWrapper<HealthAlert>().eq(HealthAlert::getStatus, "pending")
        ));
        result.put("health", getSystemHealth());
        result.put("recentLogs", logMapper.selectList(
                new LambdaQueryWrapper<SystemOperationLog>()
                        .orderByDesc(SystemOperationLog::getCreateTime)
                        .last("LIMIT 6")
        ));
        return result;
    }

    @Override
    public Object getBusinessPage(String resource, PageDTO dto, Long centerId) {
        return switch (resource) {
            case "residents" -> getResidents(dto, centerId);
            case "staff" -> getStaff(dto, centerId);
            case "activities" -> getActivities(dto, centerId);
            case "alerts" -> getAlerts(dto, centerId);
            default -> throw new CustomerException("不支持的业务资源");
        };
    }

    @Override
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> components = new LinkedHashMap<>();

        components.put("application", healthComponent("UP", "Spring Boot API 已响应"));
        result.put("application", "UP");

        try {
            Integer database = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            String status = database != null && database == 1 ? "UP" : "DOWN";
            result.put("database", status);
            components.put("database", healthComponent(status, "数据库连接探测 SELECT 1"));
        } catch (Exception e) {
            result.put("database", "DOWN");
            components.put("database", healthComponent("DOWN", "数据库连接探测失败"));
        }

        try {
            if (redisTemplate.getConnectionFactory() == null) {
                throw new IllegalStateException("Redis connection factory is not available");
            }
            RedisConnection connection = redisTemplate.getConnectionFactory().getConnection();
            String pong = connection.ping();
            connection.close();
            String status = "PONG".equalsIgnoreCase(pong) ? "UP" : "DOWN";
            result.put("redis", status);
            components.put("redis", healthComponent(status, "Redis PING 探测"));
        } catch (Exception e) {
            result.put("redis", "DOWN");
            components.put("redis", healthComponent("DOWN", "Redis PING 探测失败"));
        }
        boolean degraded = components.values().stream()
                .map(component -> (Map<?, ?>) component)
                .anyMatch(component -> !"UP".equals(component.get("status")));
        result.put("overall", degraded ? "DEGRADED" : "UP");
        result.put("degraded", degraded);
        result.put("components", components);
        result.put("checkedAt", LocalDateTime.now());
        return result;
    }

    @Override
    public Page<SystemOperationLog> getOperationLogs(
            PageDTO dto,
            String role,
            Long centerId,
            String action,
            String resourceType,
            String requestMethod,
            String riskLevel
    ) {
        LambdaQueryWrapper<SystemOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.and(query -> query
                    .like(SystemOperationLog::getUsername, dto.getKeyword())
                    .or()
                    .like(SystemOperationLog::getAction, dto.getKeyword())
                    .or()
                    .like(SystemOperationLog::getDescription, dto.getKeyword()));
        }
        if (role != null && !role.isBlank()) {
            wrapper.eq(SystemOperationLog::getRole, role);
        }
        if (centerId != null) {
            wrapper.eq(SystemOperationLog::getCenterId, centerId);
        }
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(SystemOperationLog::getResult, dto.getStatus().trim());
        }
        if (action != null && !action.isBlank()) {
            wrapper.eq(SystemOperationLog::getAction, action.trim().toUpperCase());
        }
        if (resourceType != null && !resourceType.isBlank()) {
            wrapper.eq(SystemOperationLog::getResourceType, resourceType.trim());
        }
        if (requestMethod != null && !requestMethod.isBlank()) {
            wrapper.eq(SystemOperationLog::getRequestMethod, requestMethod.trim().toUpperCase());
        }
        applyDateRange(wrapper, dto);
        applyRiskLevelFilter(wrapper, riskLevel);
        wrapper.orderByDesc(SystemOperationLog::getCreateTime);
        return logMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
    }

    @Override
    public List<SystemConfig> getConfigs() {
        return configMapper.selectList(
                new LambdaQueryWrapper<SystemConfig>().orderByAsc(SystemConfig::getId)
        );
    }

    @Override
    public void updateConfig(Long id, String value) {
        SystemConfig config = configMapper.selectById(id);
        if (config == null || !Integer.valueOf(1).equals(config.getEditable())) {
            throw new CustomerException("该配置不存在或不可编辑");
        }
        config.setConfigValue(validateConfigValue(config, value));
        config.setUpdateTime(LocalDateTime.now());
        configMapper.updateById(config);
    }

    private String validateConfigValue(SystemConfig config, String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            throw new CustomerException("配置值不能为空");
        }
        if (normalized.length() > 500) {
            throw new CustomerException("配置值不能超过 500 个字符");
        }

        String valueType = config.getValueType() == null ? "string" : config.getValueType().toLowerCase();
        if ("number".equals(valueType)) {
            try {
                new BigDecimal(normalized);
            } catch (NumberFormatException e) {
                throw new CustomerException("请输入数字");
            }
        }
        if ("boolean".equals(valueType)
                && !("true".equalsIgnoreCase(normalized) || "false".equalsIgnoreCase(normalized))) {
            throw new CustomerException("请输入 true 或 false");
        }
        if (containsHtmlTag(normalized)) {
            throw new CustomerException("配置值不能包含脚本或 HTML 标签");
        }
        if (containsSensitiveValue(normalized)) {
            throw new CustomerException("配置值不能包含密钥、令牌或连接串");
        }
        return normalized;
    }

    private Map<String, Object> healthComponent(String status, String detail) {
        return Map.of(
                "status", status,
                "detail", detail
        );
    }

    private void applyDateRange(LambdaQueryWrapper<SystemOperationLog> wrapper, PageDTO dto) {
        try {
            if (dto.getStartDate() != null && !dto.getStartDate().isBlank()) {
                wrapper.ge(SystemOperationLog::getCreateTime, LocalDate.parse(dto.getStartDate()).atStartOfDay());
            }
            if (dto.getEndDate() != null && !dto.getEndDate().isBlank()) {
                wrapper.le(SystemOperationLog::getCreateTime, LocalDate.parse(dto.getEndDate()).atTime(LocalTime.MAX));
            }
        } catch (DateTimeParseException e) {
            throw new CustomerException("日期格式不正确");
        }
    }

    private void applyRiskLevelFilter(LambdaQueryWrapper<SystemOperationLog> wrapper, String riskLevel) {
        if (riskLevel == null || riskLevel.isBlank()) {
            return;
        }
        String normalized = riskLevel.trim().toLowerCase();
        if ("high".equals(normalized)) {
            wrapper.and(query -> query
                    .in(SystemOperationLog::getResult, List.of("failure", "failed", "error"))
                    .or()
                    .eq(SystemOperationLog::getAction, "DELETE")
                    .or()
                    .eq(SystemOperationLog::getRequestMethod, "DELETE"));
            return;
        }
        if ("review".equals(normalized)) {
            wrapper.and(query -> query
                    .in(SystemOperationLog::getAction, List.of("RESET_PASSWORD", "DISABLE"))
                    .or()
                    .and(write -> write
                            .in(SystemOperationLog::getRequestMethod, List.of("POST", "PUT", "PATCH"))
                            .and(path -> path
                                    .likeRight(SystemOperationLog::getRequestPath, "/system/configs")
                                    .or()
                                    .likeRight(SystemOperationLog::getRequestPath, "/system/users")
                                    .or()
                                    .likeRight(SystemOperationLog::getRequestPath, "/system/centers"))));
        }
    }

    private boolean containsHtmlTag(String value) {
        return value.matches("(?is).*<\\s*/?\\s*[a-z][^>]*>.*");
    }

    private boolean containsSensitiveValue(String value) {
        String lower = value.toLowerCase();
        return lower.contains("secret=")
                || lower.contains("password=")
                || lower.contains("token=")
                || lower.contains("jwt=")
                || lower.contains("api_key=")
                || lower.contains("apikey=")
                || lower.contains("jdbc:")
                || lower.contains("redis://");
    }

    private Page<Elderly> getResidents(PageDTO dto, Long centerId) {
        LambdaQueryWrapper<Elderly> wrapper = new LambdaQueryWrapper<>();
        if (centerId != null) {
            wrapper.eq(Elderly::getCenterId, centerId);
        }
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(Elderly::getName, dto.getKeyword());
        }
        wrapper.orderByDesc(Elderly::getCreateTime);
        return elderlyMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
    }

    private Page<User> getStaff(PageDTO dto, Long centerId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getRole, RoleConstants.CAREGIVER)
                .select(User::getId, User::getUsername, User::getRealName, User::getPhone,
                        User::getEmail, User::getGender, User::getRole, User::getCenterId,
                        User::getStatus, User::getCreateTime, User::getUpdateTime);
        if (centerId != null) {
            wrapper.eq(User::getCenterId, centerId);
        }
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.and(query -> query
                    .like(User::getRealName, dto.getKeyword())
                    .or()
                    .like(User::getUsername, dto.getKeyword()));
        }
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
    }

    private Page<Activity> getActivities(PageDTO dto, Long centerId) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (centerId != null) {
            wrapper.eq(Activity::getCenterId, centerId);
        }
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(Activity::getTitle, dto.getKeyword());
        }
        wrapper.orderByDesc(Activity::getStartTime);
        return activityMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
    }

    private Page<HealthAlert> getAlerts(PageDTO dto, Long centerId) {
        LambdaQueryWrapper<HealthAlert> wrapper = new LambdaQueryWrapper<>();
        if (centerId != null) {
            List<Long> elderlyIds = elderlyMapper.selectList(
                    new LambdaQueryWrapper<Elderly>()
                            .select(Elderly::getId)
                            .eq(Elderly::getCenterId, centerId)
            ).stream().map(Elderly::getId).toList();
            if (elderlyIds.isEmpty()) {
                return new Page<>(dto.getCurrent(), dto.getSize(), 0);
            }
            wrapper.in(HealthAlert::getElderlyId, elderlyIds);
        }
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(HealthAlert::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(HealthAlert::getCreateTime);
        return alertMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
    }
}
