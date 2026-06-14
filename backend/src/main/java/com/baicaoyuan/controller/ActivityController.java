package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.ActivityService;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.ActivityVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/center/activities")
@PreAuthorize("hasAuthority('center_admin')")
public class ActivityController {

    @Resource
    private ActivityService activityService;

    @GetMapping
    public Result<?> getPageList(PageDTO dto) {
        return Result.success(activityService.getPageList(dto));
    }

    @GetMapping("/{id}")
    public Result<ActivityVO> getById(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ActivityDTO dto) {
        activityService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ActivityDTO dto) {
        activityService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/sign-in")
    public Result<Void> signIn(@PathVariable Long id, @RequestBody Long elderlyId) {
        activityService.signIn(id, elderlyId);
        return Result.success();
    }

    @GetMapping("/{id}/participants")
    public Result<Page<ActivityParticipantVO>> getParticipants(@PathVariable Long id, PageDTO dto) {
        return Result.success(activityService.getParticipants(id, dto));
    }
}
