package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.HealthDataDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.entity.HealthLog;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.HealthService;
import com.baicaoyuan.service.RealtimeNotificationService;
import com.baicaoyuan.vo.AlertVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import java.time.Duration;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HealthServiceImpl implements HealthService {

    @Resource
    private HealthLogMapper healthLogMapper;

    @Resource
    private HealthAlertMapper healthAlertMapper;

    @Resource
    private ElderlyMapper elderlyMapper;

    @Resource
    private CurrentUserService currentUserService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RealtimeNotificationService realtimeNotificationService;

    private static final String HEALTH_CACHE_PREFIX = "health:realtime:";

    @Override
    public void saveHealthData(HealthDataDTO dto) {
        HealthLog log = new HealthLog();
        log.setElderlyId(dto.getElderlyId());
        log.setHeartRate(dto.getHeartRate());
        log.setTemperature(dto.getTemperature());
        log.setBloodPressureHigh(dto.getBloodPressureHigh());
        log.setBloodPressureLow(dto.getBloodPressureLow());
        log.setBloodOxygen(dto.getBloodOxygen());
        log.setRecordTime(LocalDateTime.now());
        log.setDataSource("manual");
        healthLogMapper.insert(log);

        // 更新Redis缓存
        String key = HEALTH_CACHE_PREFIX + dto.getElderlyId();
        Map<String, Object> data = new HashMap<>();
        data.put("heartRate", dto.getHeartRate());
        data.put("temperature", dto.getTemperature());
        data.put("bloodPressureHigh", dto.getBloodPressureHigh());
        data.put("bloodPressureLow", dto.getBloodPressureLow());
        data.put("bloodOxygen", dto.getBloodOxygen());
        data.put("updateTime", LocalDateTime.now().toString());
        redisTemplate.opsForHash().putAll(key, data);
        redisTemplate.expire(key, Duration.ofSeconds(3600));
        realtimeNotificationService.publishHealthData(dto.getElderlyId(), data);

        // 检查告警
        checkAlerts(dto);
    }

    @Override
    public Page<HealthDataVO> getHealthData(Long elderlyId, PageDTO dto) {
        Page<HealthLog> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<HealthLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthLog::getElderlyId, elderlyId)
                .orderByDesc(HealthLog::getRecordTime);
        Page<HealthLog> result = healthLogMapper.selectPage(page, wrapper);

        Page<HealthDataVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public Map<String, Object> getRealtimeData(Long elderlyId) {
        String key = HEALTH_CACHE_PREFIX + elderlyId;
        Map<Object, Object> data = redisTemplate.opsForHash().entries(key);
        Map<String, Object> result = new HashMap<>();
        data.forEach((k, v) -> result.put(k.toString(), v));
        return result;
    }

    @Override
    public Map<String, Object> getStats(Long elderlyId, String period) {
        LocalDateTime startTime = switch (period) {
            case "day" -> LocalDateTime.now().minusDays(1);
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            default -> LocalDateTime.now().minusDays(1);
        };

        LambdaQueryWrapper<HealthLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthLog::getElderlyId, elderlyId)
                .ge(HealthLog::getRecordTime, startTime)
                .orderByDesc(HealthLog::getRecordTime);

        var logs = healthLogMapper.selectList(wrapper);

        Map<String, Object> stats = new HashMap<>();
        if (!logs.isEmpty()) {
            double avgHeartRate = logs.stream().mapToDouble(HealthLog::getHeartRate).average().orElse(0);
            double avgTemp = logs.stream().mapToDouble(HealthLog::getTemperature).average().orElse(0);
            stats.put("avgHeartRate", avgHeartRate);
            stats.put("avgTemperature", avgTemp);
            stats.put("recordCount", logs.size());
        }

        return stats;
    }

    @Override
    public Page<AlertVO> getAlerts(PageDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        List<Long> elderlyIds = elderlyMapper.selectList(
                new LambdaQueryWrapper<Elderly>()
                        .select(Elderly::getId)
                        .eq(Elderly::getCenterId, centerId)
        ).stream().map(Elderly::getId).toList();

        Page<HealthAlert> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<HealthAlert> wrapper = new LambdaQueryWrapper<>();
        if (elderlyIds.isEmpty()) {
            return new Page<>(dto.getCurrent(), dto.getSize(), 0);
        }
        wrapper.in(HealthAlert::getElderlyId, elderlyIds);

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(HealthAlert::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(HealthAlert::getCreateTime);
        Page<HealthAlert> result = healthAlertMapper.selectPage(page, wrapper);

        Page<AlertVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertAlertToVO).toList());

        return voPage;
    }

    @Override
    public void handleAlert(Long id, String status, String remark) {
        Long centerId = currentUserService.requireCenterId();
        HealthAlert alert = healthAlertMapper.selectById(id);
        if (alert == null || elderlyMapper.selectCount(
                new LambdaQueryWrapper<Elderly>()
                        .eq(Elderly::getId, alert.getElderlyId())
                        .eq(Elderly::getCenterId, centerId)
        ) == 0) {
            throw new CustomerException("资源不存在或无权访问");
        }
        alert.setStatus(status);
        alert.setHandleRemark(remark);
        alert.setHandlerId(currentUserService.getCurrentUserId());
        alert.setHandleTime(LocalDateTime.now());
        healthAlertMapper.updateById(alert);
    }

    @Override
    public Map<String, Object> getDashboardData() {
        Long centerId = currentUserService.requireCenterId();
        List<Long> elderlyIds = elderlyMapper.selectList(
                new LambdaQueryWrapper<Elderly>()
                        .select(Elderly::getId)
                        .eq(Elderly::getCenterId, centerId)
        ).stream().map(Elderly::getId).toList();

        Map<String, Object> data = new HashMap<>();
        data.put("totalElderly", elderlyIds.size());
        data.put("alerts", elderlyIds.isEmpty() ? 0 : healthAlertMapper.selectCount(
                new LambdaQueryWrapper<HealthAlert>()
                        .in(HealthAlert::getElderlyId, elderlyIds)
                        .eq(HealthAlert::getStatus, "pending")
        ));
        return data;
    }

    private void checkAlerts(HealthDataDTO dto) {
        if (dto.getHeartRate() != null) {
            if (dto.getHeartRate() > 120 || dto.getHeartRate() < 50) {
                createAlert(dto.getElderlyId(), "heart_rate", "warning",
                        "心率异常: " + dto.getHeartRate(), dto.getHeartRate(), 120.0);
            }
        }

        if (dto.getTemperature() != null && dto.getTemperature() > 38.0) {
            createAlert(dto.getElderlyId(), "temperature", "warning",
                    "体温异常: " + dto.getTemperature() + "°C", dto.getTemperature(), 38.0);
        }
    }

    private void createAlert(Long elderlyId, String type, String level, String message, Double value, Double threshold) {
        HealthAlert alert = new HealthAlert();
        alert.setElderlyId(elderlyId);
        alert.setAlertType(type);
        alert.setAlertLevel(level);
        alert.setMessage(message);
        alert.setValue(value);
        alert.setThreshold(threshold);
        alert.setStatus("pending");
        healthAlertMapper.insert(alert);
        realtimeNotificationService.publishHealthAlert(alert);
    }

    private HealthDataVO convertToVO(HealthLog log) {
        HealthDataVO vo = new HealthDataVO();
        vo.setId(log.getId());
        vo.setElderlyId(log.getElderlyId());
        vo.setHeartRate(log.getHeartRate());
        vo.setTemperature(log.getTemperature());
        vo.setBloodPressureHigh(log.getBloodPressureHigh());
        vo.setBloodPressureLow(log.getBloodPressureLow());
        vo.setBloodOxygen(log.getBloodOxygen());
        vo.setRecordTime(log.getRecordTime());
        return vo;
    }

    private AlertVO convertAlertToVO(HealthAlert alert) {
        AlertVO vo = new AlertVO();
        vo.setId(alert.getId());
        vo.setElderlyId(alert.getElderlyId());
        vo.setAlertType(alert.getAlertType());
        vo.setAlertLevel(alert.getAlertLevel());
        vo.setMessage(alert.getMessage());
        vo.setValue(alert.getValue());
        vo.setThreshold(alert.getThreshold());
        vo.setStatus(alert.getStatus());
        vo.setHandlerId(alert.getHandlerId());
        vo.setHandleRemark(alert.getHandleRemark());
        vo.setHandleTime(alert.getHandleTime());
        vo.setCreateTime(alert.getCreateTime());
        return vo;
    }
}
