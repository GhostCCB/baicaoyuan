package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.FamilyMessageDTO;
import com.baicaoyuan.service.FamilyService;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyElderlyHealthVO;
import com.baicaoyuan.vo.FamilyElderlyVO;
import com.baicaoyuan.vo.FamilyMessageTargetVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.FamilyNotificationVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baicaoyuan.vo.HealthReportVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "家属端")
@RestController
@RequestMapping("/family")
@PreAuthorize("hasAuthority('family')")
public class FamilyController {

    @Resource
    private FamilyService familyService;

    @GetMapping("/elderly")
    public Result<List<FamilyElderlyVO>> getMyElderly() {
        return Result.success(familyService.getMyElderly());
    }

    @GetMapping("/elderly/{elderlyId}/status")
    public Result<FamilyElderlyHealthVO> getElderlyStatus(@PathVariable Long elderlyId) {
        return Result.success(familyService.getElderlyStatus(elderlyId));
    }

    @GetMapping("/elderly/{elderlyId}/health-trend")
    public Result<List<HealthDataVO>> getHealthTrend(@PathVariable Long elderlyId,
                                                     @RequestParam(required = false, defaultValue = "week") String period) {
        return Result.success(familyService.getHealthTrend(elderlyId, period));
    }

    @GetMapping("/elderly/{elderlyId}/report")
    public Result<List<HealthReportVO>> getHealthReports(@PathVariable Long elderlyId,
                                                         @RequestParam(required = false) String period) {
        return Result.success(familyService.getHealthReports(elderlyId, period));
    }

    @PostMapping("/elderly/{elderlyId}/report/generate")
    public Result<HealthReportVO> generateHealthReport(@PathVariable Long elderlyId) {
        return Result.success(familyService.generateHealthReport(elderlyId));
    }

    @GetMapping("/elderly/{elderlyId}/activities")
    public Result<List<FamilyActivityVO>> getActivities(@PathVariable Long elderlyId) {
        return Result.success(familyService.getActivities(elderlyId));
    }

    @PostMapping("/elderly/{elderlyId}/activities/{activityId}/register")
    public Result<Void> registerActivity(@PathVariable Long elderlyId, @PathVariable Long activityId) {
        familyService.registerActivity(elderlyId, activityId);
        return Result.success();
    }

    @PostMapping("/elderly/{elderlyId}/activities/{activityId}/cancel")
    public Result<Void> cancelActivity(@PathVariable Long elderlyId, @PathVariable Long activityId) {
        familyService.cancelActivity(elderlyId, activityId);
        return Result.success();
    }

    @GetMapping("/notifications")
    public Result<List<FamilyNotificationVO>> getNotifications() {
        return Result.success(familyService.getNotifications());
    }

    @PutMapping("/notifications/{id}/read")
    public Result<Void> markNotificationRead(@PathVariable Long id) {
        familyService.markNotificationRead(id);
        return Result.success();
    }

    @GetMapping("/elderly/{elderlyId}/message-targets")
    public Result<List<FamilyMessageTargetVO>> getMessageTargets(@PathVariable Long elderlyId) {
        return Result.success(familyService.getMessageTargets(elderlyId));
    }

    @GetMapping("/elderly/{elderlyId}/messages")
    public Result<List<FamilyMessageVO>> getMessages(@PathVariable Long elderlyId) {
        return Result.success(familyService.getMessages(elderlyId));
    }

    @PostMapping("/elderly/{elderlyId}/message")
    public Result<FamilyMessageVO> sendMessage(@PathVariable Long elderlyId, @Valid @RequestBody FamilyMessageDTO dto) {
        return Result.success(familyService.sendMessage(elderlyId, dto));
    }

    @PutMapping("/elderly/{elderlyId}/messages/{messageId}/read")
    public Result<Void> markMessageRead(@PathVariable Long elderlyId, @PathVariable Long messageId) {
        familyService.markMessageRead(elderlyId, messageId);
        return Result.success();
    }
}
