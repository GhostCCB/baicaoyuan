package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.SystemConfigMapper;
import com.baicaoyuan.mapper.SystemOperationLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.service.impl.SystemOperationsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemOperationsServiceTest {

    @Mock private ActivityCenterMapper centerMapper;
    @Mock private UserMapper userMapper;
    @Mock private ElderlyMapper elderlyMapper;
    @Mock private ActivityMapper activityMapper;
    @Mock private HealthAlertMapper alertMapper;
    @Mock private SystemOperationLogMapper logMapper;
    @Mock private SystemConfigMapper configMapper;
    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private RedisTemplate<String, Object> redisTemplate;

    @InjectMocks
    private SystemOperationsServiceImpl service;

    @Test
    void rejectsUnknownBusinessResource() {
        assertThrows(
                CustomerException.class,
                () -> service.getBusinessPage("unknown", new PageDTO(), null)
        );
    }

    @Test
    void rejectsUpdatesToReadonlyConfiguration() {
        SystemConfig config = new SystemConfig();
        config.setId(8L);
        config.setEditable(0);
        when(configMapper.selectById(8L)).thenReturn(config);

        assertThrows(CustomerException.class, () -> service.updateConfig(8L, "value"));
        verify(configMapper, never()).updateById(config);
    }
}
