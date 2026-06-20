package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.AnnouncementDTO;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "机构公告")
@RestController
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @Operation(summary = "获取当前用户可见公告")
    @GetMapping("/announcements")
    @PreAuthorize("isAuthenticated()")
    public Result<List<Announcement>> getPublishedAnnouncements() {
        return Result.success(announcementService.getPublishedAnnouncementsForCurrentUser());
    }

    @Operation(summary = "获取机构公告列表")
    @GetMapping("/center/announcements")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<List<Announcement>> getCenterAnnouncements() {
        return Result.success(announcementService.getCenterAnnouncements());
    }

    @Operation(summary = "创建机构公告")
    @PostMapping("/center/announcements")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Announcement> createCenterAnnouncement(@Valid @RequestBody AnnouncementDTO dto) {
        return Result.success(announcementService.createCenterAnnouncement(dto));
    }

    @Operation(summary = "更新机构公告")
    @PutMapping("/center/announcements/{id}")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Void> updateCenterAnnouncement(@PathVariable Long id, @Valid @RequestBody AnnouncementDTO dto) {
        announcementService.updateCenterAnnouncement(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除机构公告")
    @DeleteMapping("/center/announcements/{id}")
    @PreAuthorize("hasAuthority('center_admin')")
    public Result<Void> deleteCenterAnnouncement(@PathVariable Long id) {
        announcementService.deleteCenterAnnouncement(id);
        return Result.success();
    }
}
