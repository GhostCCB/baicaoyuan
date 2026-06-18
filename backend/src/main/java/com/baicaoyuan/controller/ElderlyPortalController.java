package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.service.ElderlyPortalService;
import com.baicaoyuan.vo.ElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.HealthDataVO;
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

    @GetMapping("/profile")
    public Result<ElderlyVO> getProfile() {
        return Result.success(elderlyPortalService.getProfile());
    }

    @GetMapping("/activities")
    public Result<List<FamilyActivityVO>> getActivities() {
        return Result.success(elderlyPortalService.getActivities());
    }

    @GetMapping("/activities/{id}")
    public Result<FamilyActivityVO> getActivity(@PathVariable Long id) {
        return Result.success(elderlyPortalService.getActivity(id));
    }

    @PostMapping("/activities/{id}/sign-in")
    public Result<Void> signInActivity(@PathVariable Long id) {
        elderlyPortalService.signInActivity(id);
        return Result.success();
    }

    @PostMapping("/activities/{id}/assist-request")
    public Result<Map<String, Object>> requestActivityAssist(@PathVariable Long id) {
        return Result.success(elderlyPortalService.requestActivityAssist(id));
    }

    @GetMapping("/health")
    public Result<List<HealthDataVO>> getHealthTrend(@RequestParam(required = false, defaultValue = "week") String period) {
        return Result.success(elderlyPortalService.getHealthTrend(period));
    }

    @GetMapping("/health/realtime")
    public Result<HealthDataVO> getRealtimeHealth() {
        return Result.success(elderlyPortalService.getRealtimeHealth());
    }

    @GetMapping("/my-activities")
    public Result<List<FamilyActivityVO>> getMyActivities() {
        return Result.success(elderlyPortalService.getActivities());
    }

    @GetMapping("/caregiver")
    public Result<Map<String, Object>> getCaregiver() {
        return Result.success(elderlyPortalService.getCaregiver());
    }

    @GetMapping("/messages")
    public Result<List<FamilyMessageVO>> getMessages() {
        return Result.success(elderlyPortalService.getMessages());
    }

    @PostMapping("/messages")
    public Result<FamilyMessageVO> sendCaregiverMessage(@RequestBody Map<String, String> params) {
        return Result.success(elderlyPortalService.sendCaregiverMessage(params.get("content")));
    }

    @PostMapping("/sos")
    public Result<Map<String, Object>> sendSos(@RequestBody Map<String, String> params) {
        return Result.success(elderlyPortalService.sendSos(params.get("type"), params.get("description")));
    }

    @GetMapping("/announcements")
    public Result<List<Announcement>> getAnnouncements() {
        return Result.success(elderlyPortalService.getAnnouncements());
    }
}
