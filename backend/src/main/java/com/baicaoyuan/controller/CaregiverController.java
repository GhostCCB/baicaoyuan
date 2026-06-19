package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.service.CaregiverService;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.TaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "护工端")
@RestController
@RequestMapping("/caregiver")
@PreAuthorize("hasAuthority('caregiver')")
public class CaregiverController {

    @Resource
    private CaregiverService caregiverService;

    @Operation(summary = "获取护工任务分页")
    @GetMapping("/tasks")
    public Result<?> getTaskPageList(@Valid PageDTO dto) {
        return Result.success(caregiverService.getTaskPageList(dto));
    }

    @Operation(summary = "获取护工任务详情")
    @GetMapping("/tasks/{id}")
    public Result<TaskVO> getTaskById(@PathVariable Long id) {
        return Result.success(caregiverService.getTaskById(id));
    }

    @Operation(summary = "获取活动任务参与老人")
    @GetMapping("/tasks/{id}/participants")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<ActivityParticipantVO>> getTaskActivityParticipants(
            @PathVariable Long id,
            @Valid PageDTO dto) {
        return Result.success(caregiverService.getActivityParticipantsForTask(id, dto));
    }

    @Operation(summary = "创建护工任务")
    @PostMapping("/tasks")
    public Result<Void> createTask(@Valid @RequestBody TaskDTO dto) {
        caregiverService.createTask(dto);
        return Result.success();
    }

    @Operation(summary = "更新护工任务")
    @PutMapping("/tasks/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDTO dto) {
        caregiverService.updateTask(id, dto);
        return Result.success();
    }

    @Operation(summary = "完成护工任务")
    @PostMapping("/tasks/{id}/complete")
    public Result<Void> completeTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.completeTask(id, params.get("remark"));
        return Result.success();
    }

    @Operation(summary = "取消护工任务")
    @PostMapping("/tasks/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.cancelTask(id, params.get("reason"));
        return Result.success();
    }

    @Operation(summary = "获取护工排班")
    @GetMapping("/schedule")
    public Result<List<Map<String, Object>>> getSchedule(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return Result.success(caregiverService.getSchedule(startDate, endDate));
    }

    @Operation(summary = "护工签到")
    @PostMapping("/sign-in")
    public Result<Map<String, Object>> signIn(@RequestBody Map<String, Double> params) {
        return Result.success(caregiverService.signIn(params.get("latitude"), params.get("longitude")));
    }

    @Operation(summary = "预览护工签退结果")
    @GetMapping("/sign-out-preview")
    public Result<Map<String, Object>> previewSignOut() {
        return Result.success(caregiverService.previewSignOut());
    }

    @Operation(summary = "护工签退")
    @PostMapping("/sign-out")
    public Result<Map<String, Object>> signOut(@RequestBody(required = false) Map<String, Boolean> params) {
        boolean forceEarly = params != null && Boolean.TRUE.equals(params.get("forceEarly"));
        return Result.success(caregiverService.signOut(forceEarly));
    }

    @Operation(summary = "回复家属消息")
    @PostMapping("/messages/{id}/reply")
    public Result<Void> replyFamilyMessage(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.replyFamilyMessage(id, params.get("content"));
        return Result.success();
    }

    @Operation(summary = "标记家属消息已读")
    @PutMapping("/messages/{id}/read")
    public Result<Void> markFamilyMessageRead(@PathVariable Long id) {
        caregiverService.markFamilyMessageRead(id);
        return Result.success();
    }

    @Operation(summary = "获取护工服务老人")
    @GetMapping("/elderly")
    public Result<List<Map<String, Object>>> getAssignedElderly() {
        return Result.success(caregiverService.getAssignedElderly());
    }

    @Operation(summary = "获取护工家属消息")
    @GetMapping("/messages")
    public Result<List<FamilyMessageVO>> getFamilyMessages() {
        return Result.success(caregiverService.getFamilyMessages());
    }
}
