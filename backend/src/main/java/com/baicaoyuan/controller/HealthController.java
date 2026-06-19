package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.HealthDataDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.HealthService;
import com.baicaoyuan.vo.AlertVO;
import com.baicaoyuan.vo.HealthDataVO;
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(summary = "保存老人健康数据")
    @PostMapping
    public Result<Void> saveHealthData(@RequestBody HealthDataDTO dto) {
        healthService.saveHealthData(dto);
        return Result.success();
    }

    @Operation(summary = "获取老人健康数据分页")
    @GetMapping("/{elderlyId}")
    public Result<?> getHealthData(@PathVariable Long elderlyId, @Valid PageDTO dto) {
        return Result.success(healthService.getHealthData(elderlyId, dto));
    }

    @Operation(summary = "获取老人实时健康数据")
    @GetMapping("/{elderlyId}/realtime")
    public Result<Map<String, Object>> getRealtimeData(@PathVariable Long elderlyId) {
        return Result.success(healthService.getRealtimeData(elderlyId));
    }

    @Operation(summary = "获取老人健康统计")
    @GetMapping("/{elderlyId}/stats")
    public Result<Map<String, Object>> getStats(@PathVariable Long elderlyId, @RequestParam String period) {
        return Result.success(healthService.getStats(elderlyId, period));
    }

    @Operation(summary = "获取机构健康预警")
    @GetMapping("/alerts")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<?> getAlerts(@Valid PageDTO dto) {
        return Result.success(healthService.getAlerts(dto));
    }

    @Operation(summary = "处理机构健康预警")
    @PutMapping("/alerts/{id}")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Void> handleAlert(@PathVariable Long id, @RequestBody Map<String, String> params) {
        healthService.handleAlert(id, params.get("status"), params.get("remark"));
        return Result.success();
    }

    @Operation(summary = "获取机构健康看板")
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(healthService.getDashboardData());
    }
}
