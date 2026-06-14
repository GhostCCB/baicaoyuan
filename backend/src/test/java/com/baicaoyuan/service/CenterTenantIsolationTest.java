package com.baicaoyuan.service;

import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.impl.ActivityServiceImpl;
import com.baicaoyuan.service.impl.ElderlyServiceImpl;
import com.baicaoyuan.service.impl.HealthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CenterTenantIsolationTest {

    @Mock
    private ElderlyMapper elderlyMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivitySignInMapper signInMapper;

    @Mock
    private HealthAlertMapper healthAlertMapper;

    @Mock
    private HealthLogMapper healthLogMapper;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ElderlyServiceImpl elderlyService;

    @InjectMocks
    private ActivityServiceImpl activityService;

    @InjectMocks
    private HealthServiceImpl healthService;

    @Test
    void elderlyCreateAlwaysUsesCurrentInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        ElderlyDTO dto = new ElderlyDTO();
        dto.setName("王奶奶");
        dto.setCenterId(99L);

        elderlyService.create(dto);

        ArgumentCaptor<Elderly> captor = ArgumentCaptor.forClass(Elderly.class);
        verify(elderlyMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getCenterId());
    }

    @Test
    void elderlyDetailRejectsAnotherInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectOne(any())).thenReturn(null);

        assertThrows(CustomerException.class, () -> elderlyService.getById(88L));
        verify(elderlyMapper, never()).selectById(88L);
    }

    @Test
    void activityCreateAlwaysUsesCurrentInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        ActivityDTO dto = new ActivityDTO();
        dto.setTitle("书法活动");
        dto.setCenterId(99L);

        activityService.create(dto);

        ArgumentCaptor<Activity> captor = ArgumentCaptor.forClass(Activity.class);
        verify(activityMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getCenterId());
    }

    @Test
    void alertHandlingRejectsAnotherInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        HealthAlert alert = new HealthAlert();
        alert.setId(7L);
        alert.setElderlyId(88L);
        when(healthAlertMapper.selectById(7L)).thenReturn(alert);
        when(elderlyMapper.selectCount(any())).thenReturn(0L);

        assertThrows(
                CustomerException.class,
                () -> healthService.handleAlert(7L, "handled", "已电话确认")
        );
        verify(healthAlertMapper, never()).updateById(any(HealthAlert.class));
    }
}
