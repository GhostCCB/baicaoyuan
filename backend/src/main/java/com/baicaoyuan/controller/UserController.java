package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.service.UserService;
import com.baicaoyuan.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统账号管理")
@RestController
@RequestMapping("/system/users")
@PreAuthorize("hasAuthority('admin')")
public class UserController {

    @Resource
    private UserService userService;

    @Operation(summary = "获取系统账号分页")
    @GetMapping
    public Result<?> getPageList(@Valid PageDTO dto) {
        return Result.success(userService.getPageList(dto));
    }

    @Operation(summary = "获取系统账号详情")
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @Operation(summary = "创建系统账号")
    @PostMapping
    public Result<Void> create(@RequestBody UserVO dto) {
        userService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新系统账号")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserVO dto) {
        userService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除系统账号")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    @Operation(summary = "重置系统账号密码")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success();
    }

    @Operation(summary = "切换系统账号状态")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.toggleStatus(id, status);
        return Result.success();
    }
}
