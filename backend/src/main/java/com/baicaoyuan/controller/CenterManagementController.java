package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.CenterTaskDTO;
import com.baicaoyuan.dto.FamilyRelationDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.ScheduleDTO;
import com.baicaoyuan.dto.StaffDTO;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.service.AiSuggestionService;
import com.baicaoyuan.service.CenterManagementService;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ManagementAiSuggestionVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "机构管理者")
@RestController
@RequestMapping("/center")
@PreAuthorize("hasAuthority('center_admin')")
@RequiredArgsConstructor
public class CenterManagementController {

    private final CenterManagementService service;
    private final AiSuggestionService aiSuggestionService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        return Result.success(service.getDashboard());
    }

    @GetMapping("/ai-suggestions")
    public Result<ManagementAiSuggestionVO> getAiSuggestions() {
        return Result.success(aiSuggestionService.getManagementSuggestions());
    }

    @GetMapping("/staff")
    public Result<?> getStaff(@Valid PageDTO dto) {
        return Result.success(service.getStaff(dto));
    }

    @PostMapping("/staff")
    public Result<Void> createStaff(@Valid @RequestBody StaffDTO dto) {
        service.createStaff(dto);
        return Result.success();
    }

    @PutMapping("/staff/{id}")
    public Result<Void> updateStaff(@PathVariable Long id, @Valid @RequestBody StaffDTO dto) {
        service.updateStaff(id, dto);
        return Result.success();
    }

    @PutMapping("/staff/{id}/status")
    public Result<Void> toggleStaff(@PathVariable Long id, @RequestParam Integer status) {
        service.toggleStaff(id, status);
        return Result.success();
    }

    @PutMapping("/staff/{id}/password")
    public Result<Void> resetStaffPassword(@PathVariable Long id) {
        service.resetStaffPassword(id);
        return Result.success();
    }

    @GetMapping("/schedules")
    public Result<List<CaregiverSchedule>> getSchedules(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        return Result.success(service.getSchedules(startDate, endDate));
    }

    @PostMapping("/schedules")
    public Result<Void> createSchedule(@Valid @RequestBody ScheduleDTO dto) {
        service.createSchedule(dto);
        return Result.success();
    }

    @DeleteMapping("/schedules/{id}")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        service.deleteSchedule(id);
        return Result.success();
    }

    @GetMapping("/tasks")
    public Result<?> getTasks(@Valid PageDTO dto) {
        return Result.success(service.getTasks(dto));
    }

    @PostMapping("/tasks")
    public Result<Void> createTask(@Valid @RequestBody CenterTaskDTO dto) {
        service.createTask(dto);
        return Result.success();
    }

    @PutMapping("/tasks/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @Valid @RequestBody CenterTaskDTO dto) {
        service.updateTask(id, dto);
        return Result.success();
    }

    @GetMapping("/elderly/{elderlyId}/family-relations")
    public Result<List<Map<String, Object>>> getFamilyRelations(@PathVariable Long elderlyId) {
        return Result.success(service.getFamilyRelations(elderlyId));
    }

    @PostMapping("/elderly/{elderlyId}/family-relations")
    public Result<Void> addFamilyRelation(
            @PathVariable Long elderlyId,
            @Valid @RequestBody FamilyRelationDTO dto
    ) {
        service.addFamilyRelation(elderlyId, dto);
        return Result.success();
    }

    @DeleteMapping("/elderly/{elderlyId}/family-relations/{relationId}")
    public Result<Void> deleteFamilyRelation(
            @PathVariable Long elderlyId,
            @PathVariable Long relationId
    ) {
        service.deleteFamilyRelation(elderlyId, relationId);
        return Result.success();
    }

    @GetMapping("/family-messages")
    public Result<List<FamilyMessageVO>> getFamilyMessages() {
        return Result.success(service.getFamilyMessages());
    }

    @PostMapping("/family-messages/{id}/reply")
    public Result<Void> replyFamilyMessage(@PathVariable Long id, @RequestBody Map<String, String> params) {
        service.replyFamilyMessage(id, params.get("content"));
        return Result.success();
    }

    @PutMapping("/family-messages/{id}/read")
    public Result<Void> markFamilyMessageRead(@PathVariable Long id) {
        service.markFamilyMessageRead(id);
        return Result.success();
    }
}
