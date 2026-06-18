package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.HealthDataDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.HealthService;
import com.baicaoyuan.vo.AlertVO;
import com.baicaoyuan.vo.HealthDataVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "健康数据")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Resource
    private HealthService healthService;

    @PostMapping
    public Result<Void> saveHealthData(@RequestBody HealthDataDTO dto) {
        healthService.saveHealthData(dto);
        return Result.success();
    }

    @GetMapping("/{elderlyId}")
    public Result<?> getHealthData(@PathVariable Long elderlyId, @Valid PageDTO dto) {
        return Result.success(healthService.getHealthData(elderlyId, dto));
    }

    @GetMapping("/{elderlyId}/realtime")
    public Result<Map<String, Object>> getRealtimeData(@PathVariable Long elderlyId) {
        return Result.success(healthService.getRealtimeData(elderlyId));
    }

    @GetMapping("/{elderlyId}/stats")
    public Result<Map<String, Object>> getStats(@PathVariable Long elderlyId, @RequestParam String period) {
        return Result.success(healthService.getStats(elderlyId, period));
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<?> getAlerts(@Valid PageDTO dto) {
        return Result.success(healthService.getAlerts(dto));
    }

    @PutMapping("/alerts/{id}")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Void> handleAlert(@PathVariable Long id, @RequestBody Map<String, String> params) {
        healthService.handleAlert(id, params.get("status"), params.get("remark"));
        return Result.success();
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(healthService.getDashboardData());
    }
}
