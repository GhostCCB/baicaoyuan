package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.entity.SystemOperationLog;
import com.baicaoyuan.service.SystemOperationsService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "系统管理员运维")
@RestController
@RequestMapping("/system")
@PreAuthorize("hasAuthority('admin')")
@RequiredArgsConstructor
public class SystemOperationsController {

    private final SystemOperationsService service;

    @Operation(summary = "获取系统运维驾驶舱")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        return Result.success(service.getDashboard());
    }

    @Operation(summary = "获取系统业务只读分页")
    @GetMapping("/business/{resource}")
    public Result<?> getBusinessPage(
            @PathVariable String resource,
            @Valid PageDTO dto,
            @RequestParam(required = false) Long centerId
    ) {
        return Result.success(service.getBusinessPage(resource, dto, centerId));
    }

    @Operation(summary = "获取系统健康状态")
    @GetMapping("/health")
    public Result<Map<String, Object>> getSystemHealth() {
        return Result.success(service.getSystemHealth());
    }

    @Operation(summary = "获取系统操作日志")
    @GetMapping("/operation-logs")
    public Result<Page<SystemOperationLog>> getOperationLogs(
            @Valid PageDTO dto,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String requestMethod,
            @RequestParam(required = false) String riskLevel
    ) {
        return Result.success(service.getOperationLogs(dto, role, centerId, action, resourceType, requestMethod, riskLevel));
    }

    @Operation(summary = "获取系统配置")
    @GetMapping("/configs")
    public Result<List<SystemConfig>> getConfigs() {
        return Result.success(service.getConfigs());
    }

    @Operation(summary = "更新系统配置")
    @PutMapping("/configs/{id}")
    public Result<Void> updateConfig(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.updateConfig(id, body.get("value"));
        return Result.success();
    }
}
