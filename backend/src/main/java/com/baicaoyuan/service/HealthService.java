package com.baicaoyuan.service;

import com.baicaoyuan.dto.HealthDataDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.AlertVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Map;

public interface HealthService {

    void saveHealthData(HealthDataDTO dto);

    Page<HealthDataVO> getHealthData(Long elderlyId, PageDTO dto);

    Map<String, Object> getRealtimeData(Long elderlyId);

    Map<String, Object> getStats(Long elderlyId, String period);

    Page<AlertVO> getAlerts(PageDTO dto);

    void handleAlert(Long id, String status, String remark);

    Map<String, Object> getDashboardData();
}
