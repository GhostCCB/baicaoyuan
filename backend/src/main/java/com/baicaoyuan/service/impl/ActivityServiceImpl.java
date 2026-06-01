package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.service.ActivityService;
import com.baicaoyuan.vo.ActivityVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private ActivitySignInMapper signInMapper;

    @Override
    public Page<ActivityVO> getPageList(PageDTO dto) {
        Page<Activity> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(Activity::getTitle, dto.getKeyword());
        }

        if (dto.getStatus() != null) {
            wrapper.eq(Activity::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(Activity::getStartTime);
        Page<Activity> result = activityMapper.selectPage(page, wrapper);

        Page<ActivityVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public ActivityVO getById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new CustomerException("活动不存在");
        }
        return convertToVO(activity);
    }

    @Override
    public void create(ActivityDTO dto) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);
        activity.setStatus("upcoming");
        activity.setCurrentParticipants(0);
        activityMapper.insert(activity);
    }

    @Override
    public void update(Long id, ActivityDTO dto) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new CustomerException("活动不存在");
        }
        BeanUtils.copyProperties(dto, activity);
        activityMapper.updateById(activity);
    }

    @Override
    public void delete(Long id) {
        activityMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void signIn(Long activityId, Long elderlyId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new CustomerException("活动不存在");
        }

        LambdaQueryWrapper<ActivitySignIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignIn::getActivityId, activityId)
                .eq(ActivitySignIn::getElderlyId, elderlyId);
        if (signInMapper.selectCount(wrapper) > 0) {
            throw new CustomerException("已签到，无需重复签到");
        }

        ActivitySignIn signIn = new ActivitySignIn();
        signIn.setActivityId(activityId);
        signIn.setElderlyId(elderlyId);
        signIn.setSignInTime(LocalDateTime.now());
        signIn.setStatus("signed");
        signInMapper.insert(signIn);

        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityMapper.updateById(activity);
    }

    @Override
    public Page<ActivityVO> getParticipants(Long activityId) {
        LambdaQueryWrapper<ActivitySignIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignIn::getActivityId, activityId);
        return null; // 需要关联查询老人信息
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);
        return vo;
    }
}
