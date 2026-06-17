package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.entity.SystemOperationLog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface SystemOperationsService {

    Map<String, Object> getDashboard();

    Object getBusinessPage(String resource, PageDTO dto, Long centerId);

    Map<String, Object> getSystemHealth();

    Page<SystemOperationLog> getOperationLogs(
            PageDTO dto,
            String role,
            Long centerId,
            String action,
            String resourceType,
            String requestMethod,
            String riskLevel
    );

    List<SystemConfig> getConfigs();

    void updateConfig(Long id, String value);
}
