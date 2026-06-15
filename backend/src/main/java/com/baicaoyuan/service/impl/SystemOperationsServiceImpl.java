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
import java.time.LocalDateTime;
import java.util.HashMap;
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
        result.put("application", "UP");

        try {
            Integer database = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            result.put("database", database != null && database == 1 ? "UP" : "DOWN");
        } catch (Exception e) {
            result.put("database", "DOWN");
        }

        try {
            RedisConnection connection = redisTemplate.getConnectionFactory().getConnection();
            String pong = connection.ping();
            connection.close();
            result.put("redis", "PONG".equalsIgnoreCase(pong) ? "UP" : "DOWN");
        } catch (Exception e) {
            result.put("redis", "DOWN");
        }
        result.put("checkedAt", LocalDateTime.now());
        return result;
    }

    @Override
    public Page<SystemOperationLog> getOperationLogs(PageDTO dto, String role, Long centerId) {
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
        return normalized;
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
