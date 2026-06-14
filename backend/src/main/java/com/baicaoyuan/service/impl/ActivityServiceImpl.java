package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.ActivityService;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.ActivityVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private ActivitySignInMapper signInMapper;

    @Resource
    private ElderlyMapper elderlyMapper;

    @Resource
    private CurrentUserService currentUserService;

    @Override
    public Page<ActivityVO> getPageList(PageDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Page<Activity> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .eq(Activity::getCenterId, centerId);

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(Activity::getTitle, dto.getKeyword());
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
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
        return convertToVO(requireOwnedActivity(id));
    }

    private Activity requireOwnedActivity(Long id) {
        Long centerId = currentUserService.requireCenterId();
        Activity activity = activityMapper.selectOne(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getId, id)
                        .eq(Activity::getCenterId, centerId)
        );
        if (activity == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        return activity;
    }

    @Override
    public void create(ActivityDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);
        activity.setCenterId(centerId);
        activity.setStatus("upcoming");
        activity.setCurrentParticipants(0);
        activityMapper.insert(activity);
    }

    @Override
    public void update(Long id, ActivityDTO dto) {
        Activity activity = requireOwnedActivity(id);
        Long centerId = activity.getCenterId();
        BeanUtils.copyProperties(dto, activity);
        activity.setId(id);
        activity.setCenterId(centerId);
        activityMapper.updateById(activity);
    }

    @Override
    public void delete(Long id) {
        requireOwnedActivity(id);
        activityMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void signIn(Long activityId, Long elderlyId) {
        Activity activity = requireOwnedActivity(activityId);
        Long elderlyCount = elderlyMapper.selectCount(
                new LambdaQueryWrapper<Elderly>()
                        .eq(Elderly::getId, elderlyId)
                        .eq(Elderly::getCenterId, activity.getCenterId())
        );
        if (elderlyCount == 0) {
            throw new CustomerException("资源不存在或无权访问");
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
    public Page<ActivityParticipantVO> getParticipants(Long activityId, PageDTO dto) {
        requireOwnedActivity(activityId);
        Page<ActivitySignIn> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<ActivitySignIn> wrapper = new LambdaQueryWrapper<ActivitySignIn>()
                .eq(ActivitySignIn::getActivityId, activityId)
                .ne(ActivitySignIn::getStatus, "cancelled")
                .orderByDesc(ActivitySignIn::getSignInTime);
        Page<ActivitySignIn> result = signInMapper.selectPage(page, wrapper);

        List<ActivitySignIn> signIns = result.getRecords();
        Map<Long, Elderly> elderlyById = loadElderlyById(signIns);

        Page<ActivityParticipantVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(signIns.stream()
                .map(signIn -> convertToParticipantVO(signIn, elderlyById.get(signIn.getElderlyId())))
                .toList());
        return voPage;
    }

    private Map<Long, Elderly> loadElderlyById(List<ActivitySignIn> signIns) {
        List<Long> elderlyIds = signIns.stream()
                .map(ActivitySignIn::getElderlyId)
                .filter(id -> id != null)
                .distinct()
                .toList();
        if (elderlyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return elderlyMapper.selectBatchIds(elderlyIds).stream()
                .collect(Collectors.toMap(Elderly::getId, Function.identity()));
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);
        return vo;
    }

    private ActivityParticipantVO convertToParticipantVO(ActivitySignIn signIn, Elderly elderly) {
        ActivityParticipantVO vo = new ActivityParticipantVO();
        vo.setId(signIn.getId());
        vo.setActivityId(signIn.getActivityId());
        vo.setElderlyId(signIn.getElderlyId());
        vo.setStatus(signIn.getStatus());
        vo.setStatusName(participantStatusName(signIn.getStatus()));
        vo.setSignInTime(signIn.getSignInTime());
        vo.setRemark(signIn.getRemark());
        if (elderly != null) {
            vo.setElderlyName(elderly.getName());
            vo.setGender(elderly.getGender());
            vo.setRoomNumber(elderly.getRoomNumber());
            vo.setBedNumber(elderly.getBedNumber());
            vo.setCareLevel(elderly.getCareLevel());
            vo.setHealthStatus(elderly.getHealthStatus());
        } else {
            vo.setElderlyName("老人#" + signIn.getElderlyId());
        }
        return vo;
    }

    private String participantStatusName(String status) {
        return switch (status == null ? "" : status) {
            case "registered" -> "已报名";
            case "signed" -> "已签到";
            default -> "未知状态";
        };
    }
}
