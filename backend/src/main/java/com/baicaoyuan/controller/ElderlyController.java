package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.ElderlyService;
import com.baicaoyuan.vo.ElderlyVO;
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

    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(elderlyService.getPageList(dto));
    }

    @GetMapping("/{id}")
    public Result<ElderlyVO> getById(@PathVariable Long id) {
        return Result.success(elderlyService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ElderlyDTO dto) {
        elderlyService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ElderlyDTO dto) {
        elderlyService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        elderlyService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/health")
    public Result<ElderlyVO> getHealthInfo(@PathVariable Long id) {
        return Result.success(elderlyService.getHealthInfo(id));
    }
}
