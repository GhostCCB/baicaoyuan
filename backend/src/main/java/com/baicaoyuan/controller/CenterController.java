package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.CenterDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.CenterService;
import com.baicaoyuan.vo.CenterVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "系统机构管理")
@RestController
@RequestMapping("/system/centers")
@PreAuthorize("hasAuthority('admin')")
public class CenterController {

    @Resource
    private CenterService centerService;

    @Operation(summary = "获取养老机构分页")
    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(centerService.getPageList(dto));
    }

    @Operation(summary = "获取养老机构详情")
    @GetMapping("/{id}")
    public Result<CenterVO> getById(@PathVariable Long id) {
        return Result.success(centerService.getById(id));
    }

    @Operation(summary = "创建养老机构")
    @PostMapping
    public Result<Void> create(@RequestBody CenterDTO dto) {
        centerService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新养老机构")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CenterDTO dto) {
        centerService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除养老机构")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        centerService.delete(id);
        return Result.success();
    }

    @Operation(summary = "切换养老机构状态")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam String status) {
        centerService.toggleStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "获取养老机构统计")
    @GetMapping("/{id}/stats")
    public Result<Map<String, Object>> getStats(@PathVariable Long id) {
        return Result.success(centerService.getStats(id));
    }
}
