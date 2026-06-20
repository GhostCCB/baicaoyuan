package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.CenterTaskDTO;
import com.baicaoyuan.dto.FamilyRelationDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.ScheduleDTO;
import com.baicaoyuan.dto.StaffDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyElderlyRelation;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.FamilyElderlyRelationMapper;
import com.baicaoyuan.mapper.FamilyMessageMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.CenterManagementService;
import com.baicaoyuan.service.RealtimeNotificationService;
import com.baicaoyuan.util.FamilyMessageViewSupport;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.TaskVO;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CenterManagementServiceImpl implements CenterManagementService {

    private final UserMapper userMapper;
    private final ElderlyMapper elderlyMapper;
    private final ActivityMapper activityMapper;
    private final HealthAlertMapper healthAlertMapper;
    private final CaregiverScheduleMapper scheduleMapper;
    private final CaregiverTaskMapper taskMapper;
    private final FamilyElderlyRelationMapper relationMapper;
    private final FamilyMessageMapper familyMessageMapper;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    private final RealtimeNotificationService realtimeNotificationService;

    @Override
    public Map<String, Object> getDashboard() {
        Long centerId = currentUserService.requireCenterId();
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);
        List<Long> elderlyIds = getElderlyIds(centerId);

        Map<String, Object> result = new HashMap<>();
        result.put("residentCount", elderlyMapper.selectCount(
                new LambdaQueryWrapper<Elderly>().eq(Elderly::getCenterId, centerId).eq(Elderly::getStatus, 1)
        ));
        result.put("activeStaffCount", userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getCenterId, centerId)
                        .eq(User::getRole, RoleConstants.CAREGIVER)
                        .eq(User::getStatus, 1)
        ));
        result.put("todayActivityCount", activityMapper.selectCount(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getCenterId, centerId)
                        .between(Activity::getStartTime, start, end)
        ));
        result.put("pendingAlertCount", elderlyIds.isEmpty() ? 0 : healthAlertMapper.selectCount(
                new LambdaQueryWrapper<HealthAlert>()
                        .in(HealthAlert::getElderlyId, elderlyIds)
                        .eq(HealthAlert::getStatus, "pending")
        ));
        result.put("urgentAlerts", elderlyIds.isEmpty() ? List.of() : healthAlertMapper.selectList(
                new LambdaQueryWrapper<HealthAlert>()
                        .in(HealthAlert::getElderlyId, elderlyIds)
                        .eq(HealthAlert::getStatus, "pending")
                        .orderByDesc(HealthAlert::getCreateTime)
                        .last("LIMIT 5")
        ));
        result.put("todayActivities", activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getCenterId, centerId)
                        .between(Activity::getStartTime, start, end)
                        .orderByAsc(Activity::getStartTime)
                        .last("LIMIT 5")
        ));
        result.put("todaySchedules", scheduleMapper.selectList(
                new LambdaQueryWrapper<CaregiverSchedule>()
                        .eq(CaregiverSchedule::getCenterId, centerId)
                        .eq(CaregiverSchedule::getWorkDate, today.toString())
                        .last("LIMIT 8")
        ));
        return result;
    }

    @Override
    public Page<UserVO> getStaff(PageDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getCenterId, centerId)
                .eq(User::getRole, RoleConstants.CAREGIVER);
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.and(query -> query
                    .like(User::getRealName, dto.getKeyword())
                    .or()
                    .like(User::getUsername, dto.getKeyword()));
        }
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(User::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = userMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        Page<UserVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toUserVO).toList());
        return result;
    }

    @Override
    public void createStaff(StaffDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())) > 0) {
            throw new CustomerException("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole(RoleConstants.CAREGIVER);
        user.setCenterId(centerId);
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public void updateStaff(Long id, StaffDTO dto) {
        User user = requireOwnedCaregiver(id);
        String username = user.getUsername();
        BeanUtils.copyProperties(dto, user, "status");
        user.setId(id);
        user.setUsername(username);
        user.setRole(RoleConstants.CAREGIVER);
        userMapper.updateById(user);
    }

    @Override
    public void toggleStaff(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new CustomerException("不支持的账号状态");
        }
        User user = requireOwnedCaregiver(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void resetStaffPassword(Long id) {
        User user = requireOwnedCaregiver(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    public List<CaregiverSchedule> getSchedules(String startDate, String endDate) {
        Long centerId = currentUserService.requireCenterId();
        LambdaQueryWrapper<CaregiverSchedule> wrapper = new LambdaQueryWrapper<CaregiverSchedule>()
                .eq(CaregiverSchedule::getCenterId, centerId);
        if (startDate != null && endDate != null) {
            wrapper.between(CaregiverSchedule::getWorkDate, startDate, endDate);
        }
        return scheduleMapper.selectList(wrapper.orderByAsc(CaregiverSchedule::getWorkDate));
    }

    @Override
    public void createSchedule(ScheduleDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        requireCaregiverInCenter(dto.getCaregiverId(), centerId);
        CaregiverSchedule schedule = new CaregiverSchedule();
        BeanUtils.copyProperties(dto, schedule);
        schedule.setCenterId(centerId);
        schedule.setStatus("scheduled");
        scheduleMapper.insert(schedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        Long centerId = currentUserService.requireCenterId();
        CaregiverSchedule schedule = scheduleMapper.selectOne(
                new LambdaQueryWrapper<CaregiverSchedule>()
                        .eq(CaregiverSchedule::getId, id)
                        .eq(CaregiverSchedule::getCenterId, centerId)
        );
        if (schedule == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        scheduleMapper.deleteById(id);
    }

    @Override
    public Page<TaskVO> getTasks(PageDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        List<Long> caregiverIds = getCaregiverIds(centerId);
        if (caregiverIds.isEmpty()) {
            return new Page<>(dto.getCurrent(), dto.getSize(), 0);
        }

        LambdaQueryWrapper<CaregiverTask> wrapper = new LambdaQueryWrapper<CaregiverTask>()
                .in(CaregiverTask::getCaregiverId, caregiverIds);
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(CaregiverTask::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(CaregiverTask::getScheduledTime);
        Page<CaregiverTask> page = taskMapper.selectPage(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        Page<TaskVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toTaskVO).toList());
        return result;
    }

    @Override
    public void createTask(CenterTaskDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        requireCaregiverInCenter(dto.getCaregiverId(), centerId);
        requireTaskTargetInCenter(dto.getElderlyId(), dto.getActivityId(), centerId);
        CaregiverTask task = new CaregiverTask();
        BeanUtils.copyProperties(dto, task);
        task.setStatus("pending");
        taskMapper.insert(task);
        realtimeNotificationService.publishCaregiverTask(task, "created");
    }

    @Override
    public void updateTask(Long id, CenterTaskDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        requireCaregiverInCenter(dto.getCaregiverId(), centerId);
        requireTaskTargetInCenter(dto.getElderlyId(), dto.getActivityId(), centerId);
        CaregiverTask task = requireOwnedTask(id, centerId);
        String status = task.getStatus();
        BeanUtils.copyProperties(dto, task);
        task.setId(id);
        task.setStatus(status);
        taskMapper.updateById(task);
        realtimeNotificationService.publishCaregiverTask(task, "updated");
    }

    @Override
    public List<Map<String, Object>> getFamilyRelations(Long elderlyId) {
        Long centerId = currentUserService.requireCenterId();
        requireElderlyInCenter(elderlyId, centerId);
        List<FamilyElderlyRelation> relations = relationMapper.selectList(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getElderlyId, elderlyId)
        );
        List<Map<String, Object>> result = new ArrayList<>();
        for (FamilyElderlyRelation relation : relations) {
            User family = userMapper.selectById(relation.getFamilyUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("id", relation.getId());
            item.put("familyUserId", relation.getFamilyUserId());
            item.put("relation", relation.getRelation());
            item.put("realName", family == null ? "" : family.getRealName());
            item.put("phone", family == null ? "" : family.getPhone());
            result.add(item);
        }
        return result;
    }

    @Override
    public void addFamilyRelation(Long elderlyId, FamilyRelationDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        requireElderlyInCenter(elderlyId, centerId);
        User family = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId, dto.getFamilyUserId())
                        .eq(User::getRole, RoleConstants.FAMILY)
                        .eq(User::getCenterId, centerId)
                        .eq(User::getStatus, 1)
        );
        if (family == null || !centerId.equals(family.getCenterId())) {
            throw new CustomerException("家属账号不存在或不可用");
        }
        if (relationMapper.selectCount(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getElderlyId, elderlyId)
                        .eq(FamilyElderlyRelation::getFamilyUserId, dto.getFamilyUserId())
        ) > 0) {
            throw new CustomerException("该家属已关联此老人");
        }
        FamilyElderlyRelation relation = new FamilyElderlyRelation();
        relation.setElderlyId(elderlyId);
        relation.setFamilyUserId(dto.getFamilyUserId());
        relation.setRelation(dto.getRelation());
        relationMapper.insert(relation);
    }

    @Override
    public void deleteFamilyRelation(Long elderlyId, Long relationId) {
        Long centerId = currentUserService.requireCenterId();
        requireElderlyInCenter(elderlyId, centerId);
        FamilyElderlyRelation relation = relationMapper.selectOne(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getId, relationId)
                        .eq(FamilyElderlyRelation::getElderlyId, elderlyId)
        );
        if (relation == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        relationMapper.deleteById(relationId);
    }

    @Override
    public List<FamilyMessageVO> getFamilyMessages() {
        Long centerId = currentUserService.requireCenterId();
        List<Long> elderlyIds = getElderlyIds(centerId);
        if (elderlyIds.isEmpty()) {
            return List.of();
        }

        return familyMessageMapper.selectList(new LambdaQueryWrapper<FamilyMessage>()
                        .in(FamilyMessage::getElderlyId, elderlyIds)
                        .eq(FamilyMessage::getTargetType, "manager")
                        .orderByDesc(FamilyMessage::getCreateTime)
                        .last("LIMIT 20"))
                .stream()
                .map(message -> toFamilyMessageVO(
                        message,
                        elderlyMapper.selectById(message.getElderlyId()),
                        userMapper.selectById(message.getFamilyUserId()),
                        userMapper.selectById(message.getReceiverUserId())
                ))
                .toList();
    }

    @Override
    public void markFamilyMessageRead(Long messageId) {
        User manager = currentUserService.requireRole(RoleConstants.CENTER_ADMIN);
        Long centerId = currentUserService.requireCenterId();
        FamilyMessage message = familyMessageMapper.selectOne(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, messageId)
                .eq(FamilyMessage::getReceiverUserId, manager.getId())
                .eq(FamilyMessage::getTargetType, "manager")
                .last("LIMIT 1"));
        if (message == null) {
            throw new CustomerException("消息不存在或无权操作");
        }
        requireElderlyInCenter(message.getElderlyId(), centerId);
        markUnreadMessageRead(message);
    }

    @Override
    public void replyFamilyMessage(Long messageId, String content) {
        User manager = currentUserService.requireRole(RoleConstants.CENTER_ADMIN);
        Long centerId = currentUserService.requireCenterId();
        if (content == null || content.isBlank()) {
            throw new CustomerException("回复内容不能为空");
        }

        FamilyMessage original = familyMessageMapper.selectOne(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, messageId)
                .eq(FamilyMessage::getReceiverUserId, manager.getId())
                .eq(FamilyMessage::getTargetType, "manager"));
        if (original == null) {
            throw new CustomerException("消息不存在或无权回复");
        }
        requireElderlyInCenter(original.getElderlyId(), centerId);

        LocalDateTime now = LocalDateTime.now();
        FamilyMessage reply = new FamilyMessage();
        reply.setElderlyId(original.getElderlyId());
        reply.setFamilyUserId(original.getFamilyUserId());
        reply.setReceiverUserId(original.getFamilyUserId());
        reply.setTargetType("manager_reply");
        reply.setContent(content.trim());
        reply.setStatus("sent");
        reply.setCreateTime(now);
        reply.setUpdateTime(now);
        reply.setDeleted(0);
        familyMessageMapper.insert(reply);
        realtimeNotificationService.publishFamilyMessage(reply, "manager_reply");

        original.setStatus("replied");
        original.setUpdateTime(now);
        familyMessageMapper.updateById(original);
    }

    private User requireOwnedCaregiver(Long id) {
        Long centerId = currentUserService.requireCenterId();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId, id)
                        .eq(User::getRole, RoleConstants.CAREGIVER)
                        .eq(User::getCenterId, centerId)
        );
        if (user == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        return user;
    }

    private void requireCaregiverInCenter(Long caregiverId, Long centerId) {
        if (userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId, caregiverId)
                        .eq(User::getRole, RoleConstants.CAREGIVER)
                        .eq(User::getCenterId, centerId)
                        .eq(User::getStatus, 1)
        ) == 0) {
            throw new CustomerException("护理人员不存在或不属于当前机构");
        }
    }

    private void requireElderlyInCenter(Long elderlyId, Long centerId) {
        if (elderlyMapper.selectCount(
                new LambdaQueryWrapper<Elderly>()
                        .eq(Elderly::getId, elderlyId)
                        .eq(Elderly::getCenterId, centerId)
        ) == 0) {
            throw new CustomerException("资源不存在或无权访问");
        }
    }

    private void requireTaskTargetInCenter(Long elderlyId, Long activityId, Long centerId) {
        if (elderlyId == null && activityId == null) {
            throw new CustomerException("护理任务必须选择老人或活动");
        }
        if (elderlyId != null) {
            requireElderlyInCenter(elderlyId, centerId);
        }
        if (activityId != null) {
            requireActivityInCenter(activityId, centerId);
        }
    }

    private void requireActivityInCenter(Long activityId, Long centerId) {
        if (activityMapper.selectCount(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .eq(Activity::getCenterId, centerId)
        ) == 0) {
            throw new CustomerException("活动不存在或不属于当前机构");
        }
    }

    private CaregiverTask requireOwnedTask(Long id, Long centerId) {
        List<Long> caregiverIds = getCaregiverIds(centerId);
        if (caregiverIds.isEmpty()) {
            throw new CustomerException("资源不存在或无权访问");
        }
        CaregiverTask task = taskMapper.selectOne(
                new LambdaQueryWrapper<CaregiverTask>()
                        .eq(CaregiverTask::getId, id)
                        .in(CaregiverTask::getCaregiverId, caregiverIds)
        );
        if (task == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        return task;
    }

    private List<Long> getElderlyIds(Long centerId) {
        return elderlyMapper.selectList(
                new LambdaQueryWrapper<Elderly>()
                        .eq(Elderly::getCenterId, centerId)
        ).stream().map(Elderly::getId).toList();
    }

    private List<Long> getCaregiverIds(Long centerId) {
        return userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getCenterId, centerId)
                        .eq(User::getRole, RoleConstants.CAREGIVER)
        ).stream().map(User::getId).toList();
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoleName("护理人员");
        return vo;
    }

    private TaskVO toTaskVO(CaregiverTask task) {
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        User caregiver = userMapper.selectById(task.getCaregiverId());
        Elderly elderly = task.getElderlyId() == null ? null : elderlyMapper.selectById(task.getElderlyId());
        Activity activity = task.getActivityId() == null ? null : activityMapper.selectById(task.getActivityId());
        vo.setCaregiverName(caregiver == null ? "" : caregiver.getRealName());
        vo.setElderlyName(elderly == null ? "" : elderly.getName());
        if (activity != null) {
            vo.setActivityTitle(activity.getTitle());
            vo.setActivityLocation(activity.getLocation());
            vo.setActivityStartTime(activity.getStartTime());
            vo.setActivityEndTime(activity.getEndTime());
        }
        return vo;
    }

    private FamilyMessageVO toFamilyMessageVO(FamilyMessage message, Elderly elderly, User family, User receiver) {
        FamilyMessageVO vo = new FamilyMessageVO();
        vo.setId(message.getId());
        vo.setElderlyId(message.getElderlyId());
        vo.setElderlyName(elderly == null ? "" : elderly.getName());
        vo.setFamilyUserId(message.getFamilyUserId());
        vo.setFamilyName(family == null ? "" : family.getRealName());
        vo.setReceiverUserId(message.getReceiverUserId());
        vo.setReceiverName(receiver == null ? "" : receiver.getRealName());
        vo.setTargetType(message.getTargetType());
        vo.setTargetName("管理者");
        vo.setContent(message.getContent());
        vo.setStatus(message.getStatus());
        vo.setCreateTime(message.getCreateTime());
        return FamilyMessageViewSupport.enrich(vo);
    }

    private void markUnreadMessageRead(FamilyMessage message) {
        if (!"sent".equals(message.getStatus())) {
            return;
        }
        message.setStatus("read");
        message.setUpdateTime(LocalDateTime.now());
        familyMessageMapper.updateById(message);
    }
}
