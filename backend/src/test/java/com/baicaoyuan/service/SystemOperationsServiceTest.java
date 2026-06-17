package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.entity.SystemOperationLog;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.SystemConfigMapper;
import com.baicaoyuan.mapper.SystemOperationLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.service.impl.SystemOperationsServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

    @BeforeEach
    void initMybatisPlusMetadata() {
        if (TableInfoHelper.getTableInfo(SystemOperationLog.class) == null) {
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new Configuration(), ""), SystemOperationLog.class);
        }
    }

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

    @Test
    void filtersOperationLogsByResultStatus() {
        PageDTO dto = new PageDTO();
        dto.setStatus("failure");
        when(logMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(new Page<>());

        service.getOperationLogs(dto, null, null, null, null, null, null);

        ArgumentCaptor<LambdaQueryWrapper<SystemOperationLog>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(logMapper).selectPage(any(Page.class), wrapperCaptor.capture());
        LambdaQueryWrapper<SystemOperationLog> wrapper = wrapperCaptor.getValue();
        assertTrue(wrapper.getSqlSegment().contains("result"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue("failure"));
    }

    @Test
    void systemHealthReportsDegradedOverallWhenRedisIsDown() {
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).thenReturn(1);

        Map<String, Object> health = service.getSystemHealth();

        assertEquals("DEGRADED", health.get("overall"));
        assertEquals(true, health.get("degraded"));
        Map<?, ?> components = (Map<?, ?>) health.get("components");
        assertEquals("UP", ((Map<?, ?>) components.get("application")).get("status"));
        assertEquals("UP", ((Map<?, ?>) components.get("database")).get("status"));
        assertEquals("DOWN", ((Map<?, ?>) components.get("redis")).get("status"));
    }

    @Test
    void filtersOperationLogsByActionResourceMethodAndRiskLevel() {
        PageDTO dto = new PageDTO();
        when(logMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(new Page<>());

        service.getOperationLogs(dto, null, null, "UPDATE", "system_config", "PUT", "review");

        ArgumentCaptor<LambdaQueryWrapper<SystemOperationLog>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(logMapper).selectPage(any(Page.class), wrapperCaptor.capture());
        LambdaQueryWrapper<SystemOperationLog> wrapper = wrapperCaptor.getValue();
        String sqlSegment = wrapper.getSqlSegment();
        assertTrue(sqlSegment.contains("action"));
        assertTrue(containsColumn(sqlSegment, "resource_type", "resourceType"));
        assertTrue(containsColumn(sqlSegment, "request_method", "requestMethod"));
        assertTrue(containsColumn(sqlSegment, "request_path", "requestPath"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue("UPDATE"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue("system_config"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue("PUT"));
    }

    @Test
    void rejectsBlankEditableConfigurationValue() {
        SystemConfig config = editableConfig("string");
        when(configMapper.selectById(9L)).thenReturn(config);

        assertThrows(CustomerException.class, () -> service.updateConfig(9L, "   "));
        verify(configMapper, never()).updateById(config);
    }

    @Test
    void rejectsNonNumericConfigurationValue() {
        SystemConfig config = editableConfig("number");
        when(configMapper.selectById(9L)).thenReturn(config);

        assertThrows(CustomerException.class, () -> service.updateConfig(9L, "abc"));
        verify(configMapper, never()).updateById(config);
    }

    @Test
    void rejectsDangerousConfigurationValue() {
        SystemConfig config = editableConfig("string");
        when(configMapper.selectById(9L)).thenReturn(config);

        assertThrows(CustomerException.class, () -> service.updateConfig(9L, "<script>alert(1)</script>"));
        assertThrows(CustomerException.class, () -> service.updateConfig(9L, "jdbc:mysql://localhost:3306/prod"));
        assertThrows(CustomerException.class, () -> service.updateConfig(9L, "secret=abc123"));
        verify(configMapper, never()).updateById(config);
    }

    @Test
    void trimsConfigurationValueBeforeSaving() {
        SystemConfig config = editableConfig("string");
        when(configMapper.selectById(9L)).thenReturn(config);

        service.updateConfig(9L, "  百草园智慧养老  ");

        ArgumentCaptor<SystemConfig> configCaptor = ArgumentCaptor.forClass(SystemConfig.class);
        verify(configMapper).updateById(configCaptor.capture());
        assertTrue("百草园智慧养老".equals(configCaptor.getValue().getConfigValue()));
        assertTrue(configCaptor.getValue().getUpdateTime() != null);
    }

    private SystemConfig editableConfig(String valueType) {
        SystemConfig config = new SystemConfig();
        config.setId(9L);
        config.setEditable(1);
        config.setValueType(valueType);
        return config;
    }

    private boolean containsColumn(String sqlSegment, String snakeCase, String camelCase) {
        return sqlSegment.contains(snakeCase) || sqlSegment.contains(camelCase);
    }
}
