package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.entity.CaregiverElderlyAssignment;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthLog;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.CaregiverElderlyAssignmentMapper;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.FamilyMessageMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.CaregiverService;
import com.baicaoyuan.service.RealtimeNotificationService;
import com.baicaoyuan.util.FamilyMessageViewSupport;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.TaskVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CaregiverServiceImpl implements CaregiverService {

    @Resource
    private CaregiverTaskMapper taskMapper;

    @Resource
    private CaregiverScheduleMapper scheduleMapper;

    @Resource
    private CaregiverElderlyAssignmentMapper assignmentMapper;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private ActivitySignInMapper signInMapper;

    @Resource
    private ElderlyMapper elderlyMapper;

    @Resource
    private HealthLogMapper healthLogMapper;

    @Resource
    private FamilyMessageMapper familyMessageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CurrentUserService currentUserService;

    @Resource
    private RealtimeNotificationService realtimeNotificationService;

    private Clock clock = Clock.systemDefaultZone();

    public void setClock(Clock clock) {
        this.clock = clock == null ? Clock.systemDefaultZone() : clock;
    }

    @Override
    public Page<TaskVO> getTaskPageList(PageDTO dto) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        Page<CaregiverTask> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<CaregiverTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaregiverTask::getCaregiverId, caregiver.getId());

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(CaregiverTask::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(CaregiverTask::getCreateTime);
        Page<CaregiverTask> result = taskMapper.selectPage(page, wrapper);

        Page<TaskVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        Map<Long, Elderly> elderlyById = loadElderlyById(result.getRecords());
        Map<Long, Activity> activityById = loadActivityById(result.getRecords());
        voPage.setRecords(result.getRecords().stream()
                .map(task -> convertToVO(
                        task,
                        task.getElderlyId() == null ? null : elderlyById.get(task.getElderlyId()),
                        task.getActivityId() == null ? null : activityById.get(task.getActivityId())
                ))
                .toList());

        return voPage;
    }

    @Override
    public TaskVO getTaskById(Long id) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = requireOwnedTask(id, caregiver.getId());
        Activity activity = task.getActivityId() == null ? null : activityMapper.selectById(task.getActivityId());
        return convertToVO(task, task.getElderlyId() == null ? null : elderlyMapper.selectById(task.getElderlyId()), activity);
    }

    @Override
    public Page<ActivityParticipantVO> getActivityParticipantsForTask(Long taskId, PageDTO dto) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = requireOwnedTask(taskId, caregiver.getId());
        if (task.getActivityId() == null) {
            throw new CustomerException("该任务未绑定活动，无法查看活动参与者");
        }

        Page<ActivitySignIn> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<ActivitySignIn> result = signInMapper.selectPage(page, new LambdaQueryWrapper<ActivitySignIn>()
                .eq(ActivitySignIn::getActivityId, task.getActivityId())
                .ne(ActivitySignIn::getStatus, "cancelled")
                .orderByDesc(ActivitySignIn::getSignInTime));
        List<ActivitySignIn> signIns = result.getRecords();
        Map<Long, Elderly> elderlyById = loadParticipantElderlyById(signIns);

        Page<ActivityParticipantVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(signIns.stream()
                .map(signIn -> convertParticipantToVO(signIn, elderlyById.get(signIn.getElderlyId())))
                .toList());
        return voPage;
    }

    @Override
    public void createTask(TaskDTO dto) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = new CaregiverTask();
        applyTaskDto(task, dto);
        task.setCaregiverId(caregiver.getId());
        task.setStatus("pending");
        taskMapper.insert(task);
        realtimeNotificationService.publishCaregiverTask(task, "created");
    }

    @Override
    public void updateTask(Long id, TaskDTO dto) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = requireOwnedTask(id, caregiver.getId());
        applyTaskDto(task, dto);
        taskMapper.updateById(task);
        realtimeNotificationService.publishCaregiverTask(task, "updated");
    }

    @Override
    @Transactional
    public void completeTask(Long id, String remark) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = requireOwnedTask(id, caregiver.getId());
        requireTaskCanComplete(task);
        task.setStatus("completed");
        task.setCompletedTime(now());
        task.setRemark(remark);
        taskMapper.updateById(task);
        realtimeNotificationService.publishCaregiverTask(task, "completed");
    }

    @Override
    public void cancelTask(Long id, String reason) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverTask task = requireOwnedTask(id, caregiver.getId());
        requireTaskCanCancel(task);
        task.setStatus("cancelled");
        task.setRemark(reason);
        taskMapper.updateById(task);
        realtimeNotificationService.publishCaregiverTask(task, "cancelled");
    }

    @Override
    public List<Map<String, Object>> getSchedule(String startDate, String endDate) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        LambdaQueryWrapper<CaregiverSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaregiverSchedule::getCaregiverId, caregiver.getId());
        if (startDate != null && endDate != null) {
            wrapper.between(CaregiverSchedule::getWorkDate, startDate, endDate);
        }
        wrapper.orderByAsc(CaregiverSchedule::getWorkDate);
        var schedules = scheduleMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (var schedule : schedules) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", schedule.getId());
            item.put("caregiverId", schedule.getCaregiverId());
            item.put("centerId", schedule.getCenterId());
            item.put("workDate", schedule.getWorkDate());
            item.put("shiftType", schedule.getShiftType());
            item.put("shiftTypeName", shiftTypeName(schedule.getShiftType()));
            ShiftWindow window = shiftWindow(schedule);
            item.put("shiftStartTime", window.start());
            item.put("shiftEndTime", window.end());
            item.put("status", schedule.getStatus());
            item.put("statusName", scheduleStatusName(schedule.getStatus()));
            item.put("signInTime", schedule.getSignInTime());
            item.put("signInStatus", schedule.getSignInStatus());
            item.put("lateMinutes", schedule.getLateMinutes());
            item.put("signOutTime", schedule.getSignOutTime());
            item.put("signOutStatus", schedule.getSignOutStatus());
            item.put("earlyLeaveMinutes", schedule.getEarlyLeaveMinutes());
            result.add(item);
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> signIn(Double latitude, Double longitude) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        LocalDateTime now = now();
        CaregiverSchedule schedule = findSignInSchedule(caregiver, now);
        boolean existingSchedule = schedule.getId() != null;
        ShiftWindow window = shiftWindow(schedule);
        int lateMinutes = Math.max(0, (int) Duration.between(window.signInGraceEnd(), now).toMinutes());

        schedule.setSignInTime(now);
        schedule.setSignInStatus(lateMinutes > 0 ? "late" : "normal");
        schedule.setLateMinutes(lateMinutes);
        schedule.setSignInLatitude(latitude);
        schedule.setSignInLongitude(longitude);
        schedule.setStatus("working");
        if (existingSchedule) {
            scheduleMapper.updateById(schedule);
        } else {
            scheduleMapper.insert(schedule);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("scheduleId", schedule.getId());
        result.put("signInStatus", schedule.getSignInStatus());
        result.put("lateMinutes", lateMinutes);
        result.put("message", lateMinutes > 0 ? "签到成功，迟到" + lateMinutes + "分钟" : "签到成功");
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> previewSignOut() {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        CaregiverSchedule schedule = requireWorkingSchedule(caregiver);
        return buildSignOutPreview(schedule, now());
    }

    @Override
    @Transactional
    public Map<String, Object> signOut(boolean forceEarly) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        LocalDateTime now = now();
        CaregiverSchedule schedule = requireWorkingSchedule(caregiver);
        Map<String, Object> preview = buildSignOutPreview(schedule, now);
        boolean early = Boolean.TRUE.equals(preview.get("early"));
        int earlyMinutes = (int) preview.get("minutesUntilShiftEnd");
        if (early && !forceEarly) {
            throw new CustomerException("距离正常下班还有" + earlyMinutes + "分钟，请确认是否提前签退");
        }

        schedule.setSignOutTime(now);
        schedule.setSignOutStatus(early ? "early" : "normal");
        schedule.setEarlyLeaveMinutes(early ? earlyMinutes : 0);
        schedule.setStatus("off");
        scheduleMapper.updateById(schedule);
        return Map.of(
                "scheduleId", schedule.getId(),
                "signOutStatus", schedule.getSignOutStatus(),
                "earlyLeaveMinutes", schedule.getEarlyLeaveMinutes(),
                "message", early ? "已确认提前签退，早退" + earlyMinutes + "分钟" : "签退成功"
        );
    }

    @Override
    public List<Map<String, Object>> getAssignedElderly() {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        List<CaregiverElderlyAssignment> assignments = assignmentMapper.selectList(
                new LambdaQueryWrapper<CaregiverElderlyAssignment>()
                        .eq(CaregiverElderlyAssignment::getCaregiverId, caregiver.getId())
                        .eq(CaregiverElderlyAssignment::getStatus, 1)
        );
        Set<Long> assignedElderlyIds = assignments.stream()
                .map(CaregiverElderlyAssignment::getElderlyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, String> assignmentTypeByElderlyId = assignments.stream()
                .filter(item -> item.getElderlyId() != null)
                .collect(Collectors.toMap(
                        CaregiverElderlyAssignment::getElderlyId,
                        CaregiverElderlyAssignment::getAssignmentType,
                        (left, right) -> left
                ));
        LambdaQueryWrapper<Elderly> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Elderly::getStatus, 1);
        if (assignedElderlyIds.isEmpty()) {
            wrapper.eq(Elderly::getCaregiverId, caregiver.getId());
        } else {
            wrapper.and(query -> query
                    .eq(Elderly::getCaregiverId, caregiver.getId())
                    .or()
                    .in(Elderly::getId, assignedElderlyIds));
        }
        wrapper.orderByAsc(Elderly::getId);

        return elderlyMapper.selectList(wrapper).stream()
                .map(elderly -> buildAssignedElderlyItem(elderly, caregiver, assignmentTypeByElderlyId))
                .toList();
    }

    @Override
    public List<FamilyMessageVO> getFamilyMessages() {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        return familyMessageMapper.selectList(new LambdaQueryWrapper<FamilyMessage>()
                        .eq(FamilyMessage::getReceiverUserId, caregiver.getId())
                        .eq(FamilyMessage::getTargetType, "caregiver")
                        .orderByDesc(FamilyMessage::getCreateTime)
                        .last("LIMIT 20"))
                .stream()
                .map(message -> toFamilyMessageVO(
                        message,
                        elderlyMapper.selectById(message.getElderlyId()),
                        userMapper.selectById(message.getFamilyUserId()),
                        caregiver
                ))
                .toList();
    }

    @Override
    public void markFamilyMessageRead(Long messageId) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        FamilyMessage message = familyMessageMapper.selectOne(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, messageId)
                .eq(FamilyMessage::getReceiverUserId, caregiver.getId())
                .eq(FamilyMessage::getTargetType, "caregiver")
                .last("LIMIT 1"));
        if (message == null) {
            throw new CustomerException("消息不存在或无权操作");
        }
        markUnreadMessageRead(message);
    }

    @Override
    public void replyFamilyMessage(Long messageId, String content) {
        User caregiver = currentUserService.requireRole(RoleConstants.CAREGIVER);
        if (content == null || content.isBlank()) {
            throw new CustomerException("回复内容不能为空");
        }
        FamilyMessage original = familyMessageMapper.selectOne(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, messageId)
                .eq(FamilyMessage::getReceiverUserId, caregiver.getId())
                .eq(FamilyMessage::getTargetType, "caregiver"));
        if (original == null) {
            throw new CustomerException("消息不存在或无权回复");
        }

        FamilyMessage reply = new FamilyMessage();
        reply.setElderlyId(original.getElderlyId());
        reply.setFamilyUserId(original.getFamilyUserId());
        reply.setReceiverUserId(original.getFamilyUserId());
        reply.setTargetType("caregiver_reply");
        reply.setContent(content.trim());
        reply.setStatus("sent");
        reply.setCreateTime(now());
        reply.setUpdateTime(reply.getCreateTime());
        reply.setDeleted(0);
        familyMessageMapper.insert(reply);
        realtimeNotificationService.publishFamilyMessage(reply, "caregiver_reply");

        original.setStatus("replied");
        original.setUpdateTime(reply.getCreateTime());
        familyMessageMapper.updateById(original);
    }

    private Map<Long, Elderly> loadElderlyById(List<CaregiverTask> tasks) {
        List<Long> elderlyIds = tasks.stream()
                .map(CaregiverTask::getElderlyId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (elderlyIds.isEmpty()) {
            return Map.of();
        }

        return elderlyMapper.selectBatchIds(elderlyIds).stream()
                .collect(Collectors.toMap(Elderly::getId, Function.identity()));
    }

    private Map<Long, Activity> loadActivityById(List<CaregiverTask> tasks) {
        List<Long> activityIds = tasks.stream()
                .map(CaregiverTask::getActivityId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (activityIds.isEmpty()) {
            return Map.of();
        }

        return activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity()));
    }

    private Map<Long, Elderly> loadParticipantElderlyById(List<ActivitySignIn> signIns) {
        List<Long> elderlyIds = signIns.stream()
                .map(ActivitySignIn::getElderlyId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (elderlyIds.isEmpty()) {
            return Map.of();
        }

        return elderlyMapper.selectBatchIds(elderlyIds).stream()
                .collect(Collectors.toMap(Elderly::getId, Function.identity()));
    }

    private ActivityParticipantVO convertParticipantToVO(ActivitySignIn signIn, Elderly elderly) {
        ActivityParticipantVO vo = new ActivityParticipantVO();
        vo.setId(signIn.getId());
        vo.setActivityId(signIn.getActivityId());
        vo.setElderlyId(signIn.getElderlyId());
        vo.setStatus(signIn.getStatus());
        vo.setStatusName(activityParticipantStatusName(signIn.getStatus()));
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

    private Map<String, Object> buildAssignedElderlyItem(Elderly elderly, User caregiver, Map<Long, String> assignmentTypeByElderlyId) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", elderly.getId());
        item.put("name", elderly.getName());
        item.put("gender", elderly.getGender());
        item.put("genderName", genderName(elderly.getGender()));
        item.put("age", age(elderly.getBirthDate()));
        item.put("emergencyContact", elderly.getEmergencyContact());
        item.put("emergencyPhone", elderly.getEmergencyPhone());
        item.put("roomNumber", elderly.getRoomNumber());
        item.put("bedNumber", elderly.getBedNumber());
        item.put("careLevel", elderly.getCareLevel());
        item.put("medicalHistory", elderly.getMedicalHistory());
        item.put("allergies", elderly.getAllergies());
        item.put("primaryCaregiverId", elderly.getCaregiverId());
        item.put("currentCaregiverId", caregiver.getId());
        item.put("currentCaregiverName", caregiver.getRealName());
        boolean primary = caregiver.getId().equals(elderly.getCaregiverId());
        String assignmentType = primary ? "primary" : assignmentTypeByElderlyId.getOrDefault(elderly.getId(), "shift");
        item.put("serviceRelation", assignmentType);
        item.put("serviceRelationName", serviceRelationName(assignmentType));
        item.put("healthStatus", elderly.getHealthStatus());
        item.put("healthStatusName", healthStatusName(elderly.getHealthStatus()));

        HealthLog latestLog = latestHealthLog(elderly.getId());
        if (latestLog != null) {
            item.put("heartRate", latestLog.getHeartRate());
            item.put("temperature", latestLog.getTemperature());
            item.put("bloodPressureHigh", latestLog.getBloodPressureHigh());
            item.put("bloodPressureLow", latestLog.getBloodPressureLow());
            item.put("bloodPressure", bloodPressure(latestLog));
            item.put("bloodOxygen", latestLog.getBloodOxygen());
            item.put("recordTime", latestLog.getRecordTime());
        }

        return item;
    }

    private HealthLog latestHealthLog(Long elderlyId) {
        return healthLogMapper.selectOne(new LambdaQueryWrapper<HealthLog>()
                .eq(HealthLog::getElderlyId, elderlyId)
                .orderByDesc(HealthLog::getRecordTime)
                .last("LIMIT 1"));
    }

    private TaskVO convertToVO(CaregiverTask task, Elderly elderly, Activity activity) {
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        if (elderly != null) {
            vo.setElderlyName(elderly.getName());
        }
        if (activity != null) {
            vo.setActivityTitle(activity.getTitle());
            vo.setActivityLocation(activity.getLocation());
            vo.setActivityStartTime(activity.getStartTime());
            vo.setActivityEndTime(activity.getEndTime());
        }
        vo.setTaskTypeName(taskTypeName(task.getTaskType()));
        vo.setStatusName(taskStatusName(task.getStatus()));
        return vo;
    }

    private FamilyMessageVO toFamilyMessageVO(FamilyMessage message, Elderly elderly, User family, User caregiver) {
        FamilyMessageVO vo = new FamilyMessageVO();
        vo.setId(message.getId());
        vo.setElderlyId(message.getElderlyId());
        vo.setElderlyName(elderly == null ? "" : elderly.getName());
        vo.setFamilyUserId(message.getFamilyUserId());
        vo.setFamilyName(family == null ? "" : family.getRealName());
        vo.setReceiverUserId(message.getReceiverUserId());
        vo.setReceiverName(caregiver == null ? "" : caregiver.getRealName());
        vo.setTargetType(message.getTargetType());
        vo.setTargetName("护工");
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
        message.setUpdateTime(now());
        familyMessageMapper.updateById(message);
    }

    private CaregiverTask requireOwnedTask(Long id, Long caregiverId) {
        CaregiverTask task = taskMapper.selectOne(new LambdaQueryWrapper<CaregiverTask>()
                .eq(CaregiverTask::getId, id)
                .eq(CaregiverTask::getCaregiverId, caregiverId));
        if (task == null) {
            throw new CustomerException("任务不存在或无权访问");
        }
        return task;
    }

    private void requireTaskCanComplete(CaregiverTask task) {
        if ("cancelled".equals(task.getStatus())) {
            throw new CustomerException("已取消任务不能标记完成");
        }
        if ("completed".equals(task.getStatus())) {
            throw new CustomerException("任务已完成，无需重复操作");
        }
    }

    private void requireTaskCanCancel(CaregiverTask task) {
        if ("completed".equals(task.getStatus())) {
            throw new CustomerException("已完成任务不能取消");
        }
        if ("cancelled".equals(task.getStatus())) {
            throw new CustomerException("任务已取消，无需重复操作");
        }
    }

    private void applyTaskDto(CaregiverTask task, TaskDTO dto) {
        task.setElderlyId(dto.getElderlyId());
        task.setTaskType(dto.getTaskType());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setScheduledTime(parseScheduledTime(dto.getScheduledTime()));
    }

    private CaregiverSchedule findSignInSchedule(User caregiver, LocalDateTime now) {
        CaregiverSchedule schedule = scheduleMapper.selectOne(new LambdaQueryWrapper<CaregiverSchedule>()
                .eq(CaregiverSchedule::getCaregiverId, caregiver.getId())
                .eq(CaregiverSchedule::getWorkDate, now.toLocalDate().toString())
                .in(CaregiverSchedule::getStatus, List.of("scheduled", "working"))
                .orderByAsc(CaregiverSchedule::getWorkDate)
                .last("LIMIT 1"));
        if (schedule != null) {
            return schedule;
        }

        CaregiverSchedule temporary = new CaregiverSchedule();
        temporary.setCaregiverId(caregiver.getId());
        temporary.setCenterId(caregiver.getCenterId());
        temporary.setWorkDate(now.toLocalDate().toString());
        temporary.setShiftType("day");
        temporary.setStatus("scheduled");
        return temporary;
    }

    private CaregiverSchedule requireWorkingSchedule(User caregiver) {
        CaregiverSchedule schedule = scheduleMapper.selectOne(new LambdaQueryWrapper<CaregiverSchedule>()
                .eq(CaregiverSchedule::getCaregiverId, caregiver.getId())
                .eq(CaregiverSchedule::getStatus, "working")
                .orderByDesc(CaregiverSchedule::getSignInTime)
                .last("LIMIT 1"));
        if (schedule == null) {
            throw new CustomerException("当前没有可签退的上班记录");
        }
        return schedule;
    }

    private Map<String, Object> buildSignOutPreview(CaregiverSchedule schedule, LocalDateTime now) {
        ShiftWindow window = shiftWindow(schedule);
        int earlyMinutes = Math.max(0, (int) Duration.between(now, window.end()).toMinutes());
        boolean early = now.isBefore(window.end());
        return Map.of(
                "scheduleId", schedule.getId(),
                "early", early,
                "minutesUntilShiftEnd", early ? earlyMinutes : 0,
                "shiftEndTime", window.end(),
                "message", early ? "距离正常下班还有" + earlyMinutes + "分钟，确认后才会签退" : "可以正常签退"
        );
    }

    private ShiftWindow shiftWindow(CaregiverSchedule schedule) {
        LocalDate workDate = LocalDate.parse(schedule.getWorkDate());
        String shiftType = schedule.getShiftType() == null ? "day" : schedule.getShiftType();
        LocalDateTime start;
        LocalDateTime end;
        if ("night".equals(shiftType)) {
            start = workDate.atTime(22, 0);
            end = workDate.plusDays(1).atTime(8, 0);
        } else if ("evening".equals(shiftType)) {
            start = workDate.atTime(14, 0);
            end = workDate.atTime(22, 0);
        } else if ("morning".equals(shiftType)) {
            start = workDate.atTime(7, 0);
            end = workDate.atTime(15, 0);
        } else {
            start = workDate.atTime(9, 0);
            end = workDate.atTime(18, 0);
        }
        return new ShiftWindow(start, end, start.plusMinutes(15));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private LocalDateTime parseScheduledTime(String scheduledTime) {
        if (scheduledTime == null || scheduledTime.isBlank()) {
            throw new CustomerException("计划时间不能为空");
        }
        try {
            return LocalDateTime.parse(scheduledTime.replace(" ", "T"));
        } catch (DateTimeParseException exception) {
            throw new CustomerException("计划时间格式不正确");
        }
    }

    private String taskTypeName(String taskType) {
        Map<String, String> mapping = Map.of(
                "health_check", "健康检查",
                "activity_assist", "活动协助",
                "activity_host", "活动组织",
                "medication", "用药提醒",
                "meal_assist", "餐食照护"
        );
        return mapping.getOrDefault(taskType, "日常照护");
    }

    private String taskStatusName(String status) {
        Map<String, String> mapping = Map.of(
                "pending", "待处理",
                "completed", "已完成",
                "cancelled", "已取消"
        );
        return mapping.getOrDefault(status, "未知状态");
    }

    private String activityParticipantStatusName(String status) {
        return switch (status == null ? "" : status) {
            case "registered" -> "已报名";
            case "signed" -> "已签到";
            default -> "未知状态";
        };
    }

    private String shiftTypeName(String shiftType) {
        Map<String, String> mapping = Map.of(
                "day", "白班",
                "night", "夜班",
                "morning", "早班",
                "evening", "晚班"
        );
        return mapping.getOrDefault(shiftType, "常规班");
    }

    private String scheduleStatusName(String status) {
        Map<String, String> mapping = Map.of(
                "scheduled", "待上班",
                "working", "工作中",
                "off", "已下班",
                "leave", "请假"
        );
        return mapping.getOrDefault(status, "待确认");
    }

    private String serviceRelationName(String assignmentType) {
        Map<String, String> mapping = Map.of(
                "primary", "主责护工",
                "shift", "轮班服务",
                "backup", "协助照护"
        );
        return mapping.getOrDefault(assignmentType, "轮班服务");
    }

    private String healthStatusName(String status) {
        Map<String, String> mapping = Map.of(
                "normal", "状态平稳",
                "attention", "需要关注",
                "warning", "重点关注"
        );
        return mapping.getOrDefault(status, "待评估");
    }

    private String genderName(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return gender == 1 ? "男" : "女";
    }

    private Integer age(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return LocalDate.now().getYear() - birthDate.getYear();
    }

    private String bloodPressure(HealthLog log) {
        if (log.getBloodPressureHigh() == null || log.getBloodPressureLow() == null) {
            return null;
        }
        return formatNumber(log.getBloodPressureHigh()) + "/" + formatNumber(log.getBloodPressureLow());
    }

    private String formatNumber(Double value) {
        if (value == null) {
            return "";
        }
        if (value % 1 == 0) {
            return String.valueOf(value.intValue());
        }
        return String.valueOf(value);
    }

    private record ShiftWindow(LocalDateTime start, LocalDateTime end, LocalDateTime signInGraceEnd) {
    }
}
