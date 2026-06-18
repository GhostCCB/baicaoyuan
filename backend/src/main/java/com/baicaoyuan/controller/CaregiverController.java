package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.service.CaregiverService;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.TaskVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "护工端")
@RestController
@RequestMapping("/caregiver")
public class CaregiverController {

    @Resource
    private CaregiverService caregiverService;

    @GetMapping("/tasks")
    public Result<?> getTaskPageList(@Valid PageDTO dto) {
        return Result.success(caregiverService.getTaskPageList(dto));
    }

    @GetMapping("/tasks/{id}")
    public Result<TaskVO> getTaskById(@PathVariable Long id) {
        return Result.success(caregiverService.getTaskById(id));
    }

    @GetMapping("/tasks/{id}/participants")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<ActivityParticipantVO>> getTaskActivityParticipants(
            @PathVariable Long id,
            @Valid PageDTO dto) {
        return Result.success(caregiverService.getActivityParticipantsForTask(id, dto));
    }

    @PostMapping("/tasks")
    public Result<Void> createTask(@Valid @RequestBody TaskDTO dto) {
        caregiverService.createTask(dto);
        return Result.success();
    }

    @PutMapping("/tasks/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDTO dto) {
        caregiverService.updateTask(id, dto);
        return Result.success();
    }

    @PostMapping("/tasks/{id}/complete")
    public Result<Void> completeTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.completeTask(id, params.get("remark"));
        return Result.success();
    }

    @PostMapping("/tasks/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.cancelTask(id, params.get("reason"));
        return Result.success();
    }

    @GetMapping("/schedule")
    public Result<List<Map<String, Object>>> getSchedule(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return Result.success(caregiverService.getSchedule(startDate, endDate));
    }

    @PostMapping("/sign-in")
    public Result<Map<String, Object>> signIn(@RequestBody Map<String, Double> params) {
        return Result.success(caregiverService.signIn(params.get("latitude"), params.get("longitude")));
    }

    @GetMapping("/sign-out-preview")
    public Result<Map<String, Object>> previewSignOut() {
        return Result.success(caregiverService.previewSignOut());
    }

    @PostMapping("/sign-out")
    public Result<Map<String, Object>> signOut(@RequestBody(required = false) Map<String, Boolean> params) {
        boolean forceEarly = params != null && Boolean.TRUE.equals(params.get("forceEarly"));
        return Result.success(caregiverService.signOut(forceEarly));
    }

    @PostMapping("/messages/{id}/reply")
    public Result<Void> replyFamilyMessage(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.replyFamilyMessage(id, params.get("content"));
        return Result.success();
    }

    @PutMapping("/messages/{id}/read")
    public Result<Void> markFamilyMessageRead(@PathVariable Long id) {
        caregiverService.markFamilyMessageRead(id);
        return Result.success();
    }

    @GetMapping("/elderly")
    public Result<List<Map<String, Object>>> getAssignedElderly() {
        return Result.success(caregiverService.getAssignedElderly());
    }

    @GetMapping("/messages")
    public Result<List<FamilyMessageVO>> getFamilyMessages() {
        return Result.success(caregiverService.getFamilyMessages());
    }
}
