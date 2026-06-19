package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.ActivityCompletionDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.ActivityService;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.ActivityVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "机构活动管理")
@RestController
@RequestMapping("/center/activities")
@PreAuthorize("hasAuthority('center_admin')")
public class ActivityController {

    @Resource
    private ActivityService activityService;

    @Operation(summary = "获取机构活动分页")
    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(activityService.getPageList(dto));
    }

    @Operation(summary = "获取机构活动详情")
    @GetMapping("/{id}")
    public Result<ActivityVO> getById(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }

    @Operation(summary = "创建机构活动")
    @PostMapping
    public Result<Void> create(@RequestBody ActivityDTO dto) {
        activityService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新机构活动")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ActivityDTO dto) {
        activityService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除机构活动")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.delete(id);
        return Result.success();
    }

    @Operation(summary = "活动现场签到")
    @PostMapping("/{id}/sign-in")
    public Result<Void> signIn(@PathVariable Long id, @RequestBody Object payload) {
        activityService.signIn(id, resolveElderlyId(payload));
        return Result.success();
    }

    @Operation(summary = "完成机构活动")
    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody ActivityCompletionDTO dto) {
        activityService.completeActivity(id, dto);
        return Result.success();
    }

    @Operation(summary = "获取活动参与老人")
    @GetMapping("/{id}/participants")
    public Result<Page<ActivityParticipantVO>> getParticipants(@PathVariable Long id, @Valid PageDTO dto) {
        return Result.success(activityService.getParticipants(id, dto));
    }

    private Long resolveElderlyId(Object payload) {
        if (payload instanceof Number number) {
            return number.longValue();
        }
        if (payload instanceof java.util.Map<?, ?> map) {
            Object value = map.get("elderlyId");
            if (value instanceof Number number) {
                return number.longValue();
            }
            if (value instanceof String text && !text.isBlank()) {
                return Long.parseLong(text);
            }
        }
        throw new com.baicaoyuan.exception.CustomerException("请选择签到老人");
    }
}
