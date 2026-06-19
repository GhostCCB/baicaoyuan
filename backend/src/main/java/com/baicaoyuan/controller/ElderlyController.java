package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.ElderlyService;
import com.baicaoyuan.vo.ElderlyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "机构老人档案")
@RestController
@RequestMapping("/center/elderly")
@PreAuthorize("hasAuthority('center_admin')")
public class ElderlyController {

    @Resource
    private ElderlyService elderlyService;

    @Operation(summary = "获取机构老人分页")
    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(elderlyService.getPageList(dto));
    }

    @Operation(summary = "获取机构老人详情")
    @GetMapping("/{id}")
    public Result<ElderlyVO> getById(@PathVariable Long id) {
        return Result.success(elderlyService.getById(id));
    }

    @Operation(summary = "创建机构老人档案")
    @PostMapping
    public Result<Void> create(@RequestBody ElderlyDTO dto) {
        elderlyService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新机构老人档案")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ElderlyDTO dto) {
        elderlyService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除机构老人档案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        elderlyService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取机构老人健康档案")
    @GetMapping("/{id}/health")
    public Result<ElderlyVO> getHealthInfo(@PathVariable Long id) {
        return Result.success(elderlyService.getHealthInfo(id));
    }
}
