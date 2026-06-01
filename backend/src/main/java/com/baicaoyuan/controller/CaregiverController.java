package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.service.CaregiverService;
import com.baicaoyuan.vo.TaskVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/caregiver")
public class CaregiverController {

    @Resource
    private CaregiverService caregiverService;

    @GetMapping("/tasks")
    public Result<?> getTaskPageList(PageDTO dto) {
        return Result.success(caregiverService.getTaskPageList(dto));
    }

    @GetMapping("/tasks/{id}")
    public Result<TaskVO> getTaskById(@PathVariable Long id) {
        return Result.success(caregiverService.getTaskById(id));
    }

    @PostMapping("/tasks")
    public Result<Void> createTask(@RequestBody TaskDTO dto) {
        caregiverService.createTask(dto);
        return Result.success();
    }

    @PutMapping("/tasks/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @RequestBody TaskDTO dto) {
        caregiverService.updateTask(id, dto);
        return Result.success();
    }

    @PostMapping("/tasks/{id}/complete")
    public Result<Void> completeTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.completeTask(id, params.get("remark"));
        return Result.success();
    }

    @PostMapping("/tasks/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id, @RequestBody Map<String, String> params) {
        caregiverService.cancelTask(id, params.get("reason"));
        return Result.success();
    }

    @GetMapping("/schedule")
    public Result<List<Map<String, Object>>> getSchedule(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return Result.success(caregiverService.getSchedule(startDate, endDate));
    }

    @PostMapping("/sign-in")
    public Result<Void> signIn(@RequestBody Map<String, Double> params) {
        caregiverService.signIn(params.get("latitude"), params.get("longitude"));
        return Result.success();
    }

    @PostMapping("/sign-out")
    public Result<Void> signOut() {
        caregiverService.signOut();
        return Result.success();
    }

    @GetMapping("/elderly")
    public Result<List<Map<String, Object>>> getAssignedElderly() {
        return Result.success(caregiverService.getAssignedElderly());
    }
}
