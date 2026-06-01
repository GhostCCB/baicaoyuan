package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.service.CaregiverService;
import com.baicaoyuan.vo.TaskVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CaregiverServiceImpl implements CaregiverService {

    @Resource
    private CaregiverTaskMapper taskMapper;

    @Resource
    private CaregiverScheduleMapper scheduleMapper;

    @Override
    public Page<TaskVO> getTaskPageList(PageDTO dto) {
        Page<CaregiverTask> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<CaregiverTask> wrapper = new LambdaQueryWrapper<>();

        if (dto.getStatus() != null) {
            wrapper.eq(CaregiverTask::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(CaregiverTask::getCreateTime);
        Page<CaregiverTask> result = taskMapper.selectPage(page, wrapper);

        Page<TaskVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public TaskVO getTaskById(Long id) {
        CaregiverTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new CustomerException("任务不存在");
        }
        return convertToVO(task);
    }

    @Override
    public void createTask(TaskDTO dto) {
        CaregiverTask task = new CaregiverTask();
        BeanUtils.copyProperties(dto, task);
        task.setStatus("pending");
        taskMapper.insert(task);
    }

    @Override
    public void updateTask(Long id, TaskDTO dto) {
        CaregiverTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new CustomerException("任务不存在");
        }
        BeanUtils.copyProperties(dto, task);
        taskMapper.updateById(task);
    }

    @Override
    @Transactional
    public void completeTask(Long id, String remark) {
        CaregiverTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new CustomerException("任务不存在");
        }
        task.setStatus("completed");
        task.setCompletedTime(LocalDateTime.now());
        task.setRemark(remark);
        taskMapper.updateById(task);
    }

    @Override
    public void cancelTask(Long id, String reason) {
        CaregiverTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new CustomerException("任务不存在");
        }
        task.setStatus("cancelled");
        task.setRemark(reason);
        taskMapper.updateById(task);
    }

    @Override
    public List<Map<String, Object>> getSchedule(String startDate, String endDate) {
        LambdaQueryWrapper<CaregiverSchedule> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between(CaregiverSchedule::getWorkDate, startDate, endDate);
        }
        var schedules = scheduleMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (var schedule : schedules) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", schedule.getId());
            item.put("workDate", schedule.getWorkDate());
            item.put("shiftType", schedule.getShiftType());
            item.put("status", schedule.getStatus());
            item.put("signInTime", schedule.getSignInTime());
            item.put("signOutTime", schedule.getSignOutTime());
            result.add(item);
        }

        return result;
    }

    @Override
    @Transactional
    public void signIn(Double latitude, Double longitude) {
        CaregiverSchedule schedule = new CaregiverSchedule();
        schedule.setWorkDate(LocalDateTime.now().toLocalDate().toString());
        schedule.setSignInTime(LocalDateTime.now());
        schedule.setShiftType("day");
        schedule.setStatus("working");
        scheduleMapper.insert(schedule);
    }

    @Override
    @Transactional
    public void signOut() {
        LambdaQueryWrapper<CaregiverSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaregiverSchedule::getWorkDate, LocalDateTime.now().toLocalDate().toString())
                .eq(CaregiverSchedule::getStatus, "working")
                .orderByDesc(CaregiverSchedule::getCreateTime)
                .last("LIMIT 1");

        CaregiverSchedule schedule = scheduleMapper.selectOne(wrapper);
        if (schedule != null) {
            schedule.setSignOutTime(LocalDateTime.now());
            schedule.setStatus("off");
            scheduleMapper.updateById(schedule);
        }
    }

    @Override
    public List<Map<String, Object>> getAssignedElderly() {
        // 实际实现需要关联查询
        return new ArrayList<>();
    }

    private TaskVO convertToVO(CaregiverTask task) {
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }
}
