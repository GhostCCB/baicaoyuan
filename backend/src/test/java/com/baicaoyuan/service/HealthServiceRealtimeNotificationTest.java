package com.baicaoyuan.service;

import com.baicaoyuan.dto.HealthDataDTO;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.impl.HealthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthServiceRealtimeNotificationTest {

    @Mock private HealthLogMapper healthLogMapper;
    @Mock private HealthAlertMapper healthAlertMapper;
    @Mock private ElderlyMapper elderlyMapper;
    @Mock private CurrentUserService currentUserService;
    @Mock private RedisTemplate<String, Object> redisTemplate;
    @Mock private HashOperations<String, Object, Object> hashOperations;
    @Mock private RealtimeNotificationService realtimeNotificationService;

    @InjectMocks
    private HealthServiceImpl healthService;

    @Test
    void saveHealthDataPublishesRealtimeDataAndWarningAlert() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        HealthDataDTO dto = new HealthDataDTO();
        dto.setElderlyId(1L);
        dto.setHeartRate(128.0);
        dto.setTemperature(38.5);
        dto.setBloodPressureHigh(148.0);
        dto.setBloodPressureLow(92.0);
        dto.setBloodOxygen(96.0);

        healthService.saveHealthData(dto);

        ArgumentCaptor<Map<String, Object>> realtimeCaptor = ArgumentCaptor.forClass(Map.class);
        verify(realtimeNotificationService).publishHealthData(eq(1L), realtimeCaptor.capture());
        assertEquals(128.0, realtimeCaptor.getValue().get("heartRate"));
        assertEquals(38.5, realtimeCaptor.getValue().get("temperature"));
        assertTrue(realtimeCaptor.getValue().containsKey("updateTime"));

        ArgumentCaptor<HealthAlert> alertCaptor = ArgumentCaptor.forClass(HealthAlert.class);
        verify(realtimeNotificationService, org.mockito.Mockito.atLeastOnce()).publishHealthAlert(alertCaptor.capture());
        assertTrue(alertCaptor.getAllValues().stream().anyMatch(alert ->
                "heart_rate".equals(alert.getAlertType()) && alert.getMessage().contains("心率异常")
        ));
    }
}
