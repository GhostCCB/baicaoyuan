package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.CenterDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.CenterService;
import com.baicaoyuan.vo.CenterVO;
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

    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(centerService.getPageList(dto));
    }

    @GetMapping("/{id}")
    public Result<CenterVO> getById(@PathVariable Long id) {
        return Result.success(centerService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody CenterDTO dto) {
        centerService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CenterDTO dto) {
        centerService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        centerService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam String status) {
        centerService.toggleStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{id}/stats")
    public Result<Map<String, Object>> getStats(@PathVariable Long id) {
        return Result.success(centerService.getStats(id));
    }
}
