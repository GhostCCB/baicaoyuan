package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.service.ElderlyPortalService;
import com.baicaoyuan.vo.ElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.HealthDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "老人端")
@RestController
@RequestMapping("/elderly")
@PreAuthorize("hasAuthority('elderly')")
public class ElderlyPortalController {

    @Resource
    private ElderlyPortalService elderlyPortalService;

    @Operation(summary = "获取老人端个人档案")
    @GetMapping("/profile")
    public Result<ElderlyVO> getProfile() {
        return Result.success(elderlyPortalService.getProfile());
    }

    @Operation(summary = "获取老人可参加活动")
    @GetMapping("/activities")
    public Result<List<FamilyActivityVO>> getActivities() {
        return Result.success(elderlyPortalService.getActivities());
    }

    @Operation(summary = "获取老人活动详情")
    @GetMapping("/activities/{id}")
    public Result<FamilyActivityVO> getActivity(@PathVariable Long id) {
        return Result.success(elderlyPortalService.getActivity(id));
    }

    @Operation(summary = "老人活动签到")
    @PostMapping("/activities/{id}/sign-in")
    public Result<Void> signInActivity(@PathVariable Long id) {
        elderlyPortalService.signInActivity(id);
        return Result.success();
    }

    @Operation(summary = "请求护工协助活动")
    @PostMapping("/activities/{id}/assist-request")
    public Result<Map<String, Object>> requestActivityAssist(@PathVariable Long id) {
        return Result.success(elderlyPortalService.requestActivityAssist(id));
    }

    @Operation(summary = "获取老人健康趋势")
    @GetMapping("/health")
    public Result<List<HealthDataVO>> getHealthTrend(@RequestParam(required = false, defaultValue = "week") String period) {
        return Result.success(elderlyPortalService.getHealthTrend(period));
    }

    @Operation(summary = "获取老人实时健康数据")
    @GetMapping("/health/realtime")
    public Result<HealthDataVO> getRealtimeHealth() {
        return Result.success(elderlyPortalService.getRealtimeHealth());
    }

    @Operation(summary = "获取老人已报名活动")
    @GetMapping("/my-activities")
    public Result<List<FamilyActivityVO>> getMyActivities() {
        return Result.success(elderlyPortalService.getActivities());
    }

    @Operation(summary = "获取老人对应护工")
    @GetMapping("/caregiver")
    public Result<Map<String, Object>> getCaregiver() {
        return Result.success(elderlyPortalService.getCaregiver());
    }

    @Operation(summary = "获取老人消息")
    @GetMapping("/messages")
    public Result<List<FamilyMessageVO>> getMessages() {
        return Result.success(elderlyPortalService.getMessages());
    }

    @Operation(summary = "老人发送护工消息")
    @PostMapping("/messages")
    public Result<FamilyMessageVO> sendCaregiverMessage(@RequestBody Map<String, String> params) {
        return Result.success(elderlyPortalService.sendCaregiverMessage(params.get("content")));
    }

    @Operation(summary = "老人紧急呼叫")
    @PostMapping("/sos")
    public Result<Map<String, Object>> sendSos(@RequestBody Map<String, String> params) {
        return Result.success(elderlyPortalService.sendSos(params.get("type"), params.get("description")));
    }

    @Operation(summary = "获取老人端公告")
    @GetMapping("/announcements")
    public Result<List<Announcement>> getAnnouncements() {
        return Result.success(elderlyPortalService.getAnnouncements());
    }
}
