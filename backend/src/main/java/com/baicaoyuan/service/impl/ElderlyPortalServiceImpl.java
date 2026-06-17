package com.baicaoyuan.service.impl;

import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthLog;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.AnnouncementMapper;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.FamilyMessageMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.ElderlyPortalService;
import com.baicaoyuan.vo.ElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ElderlyPortalServiceImpl implements ElderlyPortalService {

    private final CurrentUserService currentUserService;
    private final ElderlyMapper elderlyMapper;
    private final HealthLogMapper healthLogMapper;
    private final ActivityMapper activityMapper;
    private final ActivitySignInMapper activitySignInMapper;
    private final CaregiverTaskMapper caregiverTaskMapper;
    private final CaregiverScheduleMapper scheduleMapper;
    private final FamilyMessageMapper familyMessageMapper;
    private final AnnouncementMapper announcementMapper;
    private final UserMapper userMapper;

    @Override
    public ElderlyVO getProfile() {
        Elderly elderly = currentElderlyContext().elderly();
        return toElderlyVO(elderly, findCaregiver(elderly));
    }

    @Override
    public HealthDataVO getRealtimeHealth() {
        Elderly elderly = currentElderlyContext().elderly();
        HealthLog latestLog = healthLogMapper.selectOne(new LambdaQueryWrapper<HealthLog>()
                .eq(HealthLog::getElderlyId, elderly.getId())
                .orderByDesc(HealthLog::getRecordTime)
                .last("LIMIT 1"));
        if (latestLog == null) {
            HealthDataVO empty = new HealthDataVO();
            empty.setElderlyId(elderly.getId());
            empty.setElderlyName(elderly.getName());
            empty.setStatus("unknown");
            empty.setTrend("flat");
            return empty;
        }
        return toHealthDataVO(latestLog, elderly.getName(), null);
    }

    @Override
    public List<HealthDataVO> getHealthTrend(String period) {
        Elderly elderly = currentElderlyContext().elderly();
        List<HealthLog> logs = healthLogMapper.selectList(new LambdaQueryWrapper<HealthLog>()
                .eq(HealthLog::getElderlyId, elderly.getId())
                .ge(HealthLog::getRecordTime, trendStart(period))
                .orderByAsc(HealthLog::getRecordTime));

        Double previousHeartRate = null;
        java.util.ArrayList<HealthDataVO> result = new java.util.ArrayList<>();
        for (HealthLog log : logs) {
            result.add(toHealthDataVO(log, elderly.getName(), previousHeartRate));
            previousHeartRate = log.getHeartRate();
        }
        return result;
    }

    @Override
    public List<FamilyActivityVO> getActivities() {
        Elderly elderly = currentElderlyContext().elderly();
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getCenterId, elderly.getCenterId())
                .in(Activity::getStatus, List.of("upcoming", "ongoing"))
                .orderByAsc(Activity::getStartTime));
        if (activities.isEmpty()) {
            return List.of();
        }

        List<Long> activityIds = activities.stream().map(Activity::getId).toList();
        Map<Long, ActivitySignIn> participationByActivity = activitySignInMapper.selectList(
                        new LambdaQueryWrapper<ActivitySignIn>()
                                .eq(ActivitySignIn::getElderlyId, elderly.getId())
                                .in(ActivitySignIn::getActivityId, activityIds))
                .stream()
                .collect(Collectors.toMap(ActivitySignIn::getActivityId, Function.identity(), (left, right) -> left));
        Map<Long, CaregiverTask> assistTaskByActivity = caregiverTaskMapper.selectList(
                        new LambdaQueryWrapper<CaregiverTask>()
                                .eq(CaregiverTask::getElderlyId, elderly.getId())
                                .eq(CaregiverTask::getTaskType, "activity_assist")
                                .eq(CaregiverTask::getStatus, "pending")
                                .in(CaregiverTask::getActivityId, activityIds))
                .stream()
                .filter(task -> task.getActivityId() != null)
                .collect(Collectors.toMap(CaregiverTask::getActivityId, Function.identity(), (left, right) -> left));

        return activities.stream()
                .map(activity -> toActivityVO(
                        activity,
                        elderly,
                        participationByActivity.get(activity.getId()),
                        assistTaskByActivity.containsKey(activity.getId())
                ))
                .toList();
    }

    @Override
    public FamilyActivityVO getActivity(Long activityId) {
        Elderly elderly = currentElderlyContext().elderly();
        Activity activity = requireOwnedActivity(activityId, elderly);
        ActivitySignIn participation = findParticipation(activityId, elderly.getId());
        boolean assistRequested = caregiverTaskMapper.selectCount(new LambdaQueryWrapper<CaregiverTask>()
                .eq(CaregiverTask::getElderlyId, elderly.getId())
                .eq(CaregiverTask::getActivityId, activityId)
                .eq(CaregiverTask::getTaskType, "activity_assist")
                .eq(CaregiverTask::getStatus, "pending")) > 0;
        return toActivityVO(activity, elderly, participation, assistRequested);
    }

    @Override
    @Transactional
    public void signInActivity(Long activityId) {
        Elderly elderly = currentElderlyContext().elderly();
        Activity activity = requireOwnedActivity(activityId, elderly);
        if (!"upcoming".equals(activity.getStatus()) && !"ongoing".equals(activity.getStatus())) {
            throw new CustomerException("该活动暂不可参加");
        }

        ActivitySignIn existing = findParticipation(activityId, elderly.getId());
        if (existing != null && !"cancelled".equals(existing.getStatus())) {
            return;
        }

        ActivitySignIn signIn = existing == null ? new ActivitySignIn() : existing;
        if (existing == null) {
            signIn.setActivityId(activityId);
            signIn.setElderlyId(elderly.getId());
        }
        signIn.setStatus("registered");
        signIn.setRemark("elderly");
        signIn.setSignInTime(LocalDateTime.now());
        if (existing == null) {
            activitySignInMapper.insert(signIn);
        } else {
            activitySignInMapper.updateById(signIn);
        }

        activity.setCurrentParticipants((activity.getCurrentParticipants() == null ? 0 : activity.getCurrentParticipants()) + 1);
        activityMapper.updateById(activity);
    }

    @Override
    @Transactional
    public Map<String, Object> requestActivityAssist(Long activityId) {
        Elderly elderly = currentElderlyContext().elderly();
        Activity activity = requireOwnedActivity(activityId, elderly);
        Long caregiverId = requireCaregiverId(elderly);

        CaregiverTask existingTask = caregiverTaskMapper.selectOne(new LambdaQueryWrapper<CaregiverTask>()
                .eq(CaregiverTask::getCaregiverId, caregiverId)
                .eq(CaregiverTask::getElderlyId, elderly.getId())
                .eq(CaregiverTask::getActivityId, activity.getId())
                .eq(CaregiverTask::getTaskType, "activity_assist")
                .eq(CaregiverTask::getStatus, "pending")
                .last("LIMIT 1"));
        if (existingTask != null) {
            return Map.of(
                    "message", "已通知护工协助您参加活动",
                    "taskId", existingTask.getId() == null ? "" : existingTask.getId()
            );
        }

        CaregiverTask task = new CaregiverTask();
        task.setCaregiverId(caregiverId);
        task.setElderlyId(elderly.getId());
        task.setActivityId(activity.getId());
        task.setTaskType("activity_assist");
        task.setTitle("协助参加" + activity.getTitle());
        task.setDescription(elderly.getName() + "请求护工协助参加活动：" + activity.getTitle());
        task.setScheduledTime(activity.getStartTime() == null ? LocalDateTime.now() : activity.getStartTime());
        task.setStatus("pending");
        caregiverTaskMapper.insert(task);

        return Map.of(
                "message", "已通知护工协助您参加活动",
                "taskId", task.getId() == null ? "" : task.getId()
        );
    }

    @Override
    public Map<String, Object> getCaregiver() {
        Elderly elderly = currentElderlyContext().elderly();
        User caregiver = findCaregiver(elderly);
        if (caregiver == null) {
            throw new CustomerException("该老人暂未配置对应护工");
        }

        CaregiverSchedule schedule = scheduleMapper.selectOne(new LambdaQueryWrapper<CaregiverSchedule>()
                .eq(CaregiverSchedule::getCaregiverId, caregiver.getId())
                .eq(CaregiverSchedule::getWorkDate, LocalDate.now().toString())
                .orderByDesc(CaregiverSchedule::getId)
                .last("LIMIT 1"));

        Map<String, Object> result = new HashMap<>();
        result.put("id", caregiver.getId());
        result.put("name", caregiver.getRealName());
        result.put("phone", caregiver.getPhone());
        result.put("shiftType", schedule == null ? "" : schedule.getShiftType());
        result.put("shiftTypeName", schedule == null ? "今日未排班" : shiftTypeName(schedule.getShiftType()));
        result.put("shiftPeriod", schedule == null ? "请联系服务台确认" : shiftPeriod(schedule.getShiftType()));
        result.put("scheduleStatus", schedule == null ? "" : schedule.getStatus());
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> sendSos(String type, String description) {
        Elderly elderly = currentElderlyContext().elderly();
        Long caregiverId = requireCaregiverId(elderly);

        CaregiverTask task = new CaregiverTask();
        task.setCaregiverId(caregiverId);
        task.setElderlyId(elderly.getId());
        task.setTaskType("health_check");
        task.setTitle(sosTitle(type));
        task.setDescription(elderly.getName() + "发起求助：" + normalizeContent(description, "老人发起一键求助，请尽快前往查看。"));
        task.setScheduledTime(LocalDateTime.now());
        task.setStatus("pending");
        caregiverTaskMapper.insert(task);

        return Map.of(
                "message", "已通知当班护工，请保持在安全位置等待协助",
                "taskId", task.getId() == null ? "" : task.getId()
        );
    }

    @Override
    public List<FamilyMessageVO> getMessages() {
        CurrentElderly context = currentElderlyContext();
        List<FamilyMessage> messages = familyMessageMapper.selectList(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getFamilyUserId, context.user().getId())
                .eq(FamilyMessage::getElderlyId, context.elderly().getId())
                .orderByDesc(FamilyMessage::getCreateTime)
                .last("LIMIT 30"));

        return messages.stream()
                .map(message -> toFamilyMessageVO(
                        message,
                        context.elderly(),
                        userMapper.selectById(message.getFamilyUserId()),
                        userMapper.selectById(message.getReceiverUserId())
                ))
                .toList();
    }

    @Override
    @Transactional
    public FamilyMessageVO sendCaregiverMessage(String content) {
        CurrentElderly context = currentElderlyContext();
        Long caregiverId = requireCaregiverId(context.elderly());

        FamilyMessage message = new FamilyMessage();
        message.setElderlyId(context.elderly().getId());
        message.setFamilyUserId(context.user().getId());
        message.setReceiverUserId(caregiverId);
        message.setTargetType("caregiver");
        message.setContent(normalizeContent(content, null));
        message.setStatus("sent");
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(message.getCreateTime());
        message.setDeleted(0);
        familyMessageMapper.insert(message);

        return toFamilyMessageVO(message, context.elderly(), context.user(), findCaregiver(context.elderly()));
    }

    @Override
    public List<Announcement> getAnnouncements() {
        Elderly elderly = currentElderlyContext().elderly();
        LocalDateTime now = LocalDateTime.now();
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, "published")
                .and(wrapper -> wrapper.eq(Announcement::getCenterId, elderly.getCenterId()).or().isNull(Announcement::getCenterId))
                .and(wrapper -> wrapper.isNull(Announcement::getExpireTime).or().ge(Announcement::getExpireTime, now))
                .orderByDesc(Announcement::getPriority)
                .orderByDesc(Announcement::getPublishTime)
                .last("LIMIT 10"));
    }

    private CurrentElderly currentElderlyContext() {
        User user = currentUserService.requireRole(RoleConstants.ELDERLY);
        if (user.getCenterId() == null || user.getRealName() == null || user.getRealName().isBlank()) {
            throw new CustomerException("老人账号尚未绑定机构档案");
        }

        Elderly elderly = elderlyMapper.selectOne(new LambdaQueryWrapper<Elderly>()
                .eq(Elderly::getCenterId, user.getCenterId())
                .eq(Elderly::getName, user.getRealName())
                .eq(Elderly::getStatus, 1)
                .last("LIMIT 1"));
        if (elderly == null) {
            throw new CustomerException("老人档案未绑定，请联系管理者处理");
        }
        return new CurrentElderly(user, elderly);
    }

    private Activity requireOwnedActivity(Long activityId, Elderly elderly) {
        Activity activity = activityMapper.selectOne(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .eq(Activity::getCenterId, elderly.getCenterId())
                .last("LIMIT 1"));
        if (activity == null) {
            throw new CustomerException("活动不存在或无权访问");
        }
        return activity;
    }

    private Long requireCaregiverId(Elderly elderly) {
        if (elderly.getCaregiverId() == null) {
            throw new CustomerException("该老人暂未配置对应护工");
        }
        return elderly.getCaregiverId();
    }

    private User findCaregiver(Elderly elderly) {
        if (elderly.getCaregiverId() == null) {
            return null;
        }
        User caregiver = userMapper.selectById(elderly.getCaregiverId());
        if (caregiver == null || !RoleConstants.CAREGIVER.equals(caregiver.getRole())) {
            return null;
        }
        return caregiver;
    }

    private ActivitySignIn findParticipation(Long activityId, Long elderlyId) {
        return activitySignInMapper.selectOne(new LambdaQueryWrapper<ActivitySignIn>()
                .eq(ActivitySignIn::getActivityId, activityId)
                .eq(ActivitySignIn::getElderlyId, elderlyId)
                .last("LIMIT 1"));
    }

    private ElderlyVO toElderlyVO(Elderly elderly, User caregiver) {
        ElderlyVO vo = new ElderlyVO();
        vo.setId(elderly.getId());
        vo.setName(elderly.getName());
        vo.setGender(elderly.getGender());
        vo.setGenderName(genderName(elderly.getGender()));
        vo.setBirthDate(elderly.getBirthDate());
        vo.setAge(age(elderly.getBirthDate()));
        vo.setIdCard(elderly.getIdCard());
        vo.setPhone(elderly.getPhone());
        vo.setAddress(elderly.getAddress());
        vo.setRoomNumber(elderly.getRoomNumber());
        vo.setBedNumber(elderly.getBedNumber());
        vo.setCareLevel(elderly.getCareLevel());
        vo.setEmergencyContact(elderly.getEmergencyContact());
        vo.setEmergencyPhone(elderly.getEmergencyPhone());
        vo.setMedicalHistory(elderly.getMedicalHistory());
        vo.setAllergies(elderly.getAllergies());
        vo.setHealthStatus(elderly.getHealthStatus());
        vo.setCenterId(elderly.getCenterId());
        vo.setCaregiverId(elderly.getCaregiverId());
        vo.setCaregiverName(caregiver == null ? "" : caregiver.getRealName());
        vo.setPhoto(elderly.getPhoto());
        vo.setStatus(elderly.getStatus());
        vo.setCreateTime(elderly.getCreateTime());
        return vo;
    }

    private HealthDataVO toHealthDataVO(HealthLog log, String elderlyName, Double previousHeartRate) {
        HealthDataVO vo = new HealthDataVO();
        vo.setId(log.getId());
        vo.setElderlyId(log.getElderlyId());
        vo.setElderlyName(elderlyName);
        vo.setHeartRate(log.getHeartRate());
        vo.setTemperature(log.getTemperature());
        vo.setBloodPressureHigh(log.getBloodPressureHigh());
        vo.setBloodPressureLow(log.getBloodPressureLow());
        vo.setBloodOxygen(log.getBloodOxygen());
        vo.setRecordTime(log.getRecordTime());
        vo.setStatus(healthLogStatus(log));
        vo.setTrend(heartRateTrend(previousHeartRate, log.getHeartRate()));
        return vo;
    }

    private FamilyActivityVO toActivityVO(Activity activity,
                                          Elderly elderly,
                                          ActivitySignIn participation,
                                          boolean assistRequested) {
        FamilyActivityVO vo = new FamilyActivityVO();
        vo.setId(activity.getId());
        vo.setTitle(activity.getTitle());
        vo.setDescription(activity.getDescription());
        vo.setCenterId(activity.getCenterId());
        vo.setLocation(activity.getLocation());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setMaxParticipants(activity.getMaxParticipants());
        vo.setCurrentParticipants(activity.getCurrentParticipants());
        vo.setStatus(activity.getStatus());
        vo.setCoverImage(activity.getCoverImage());
        vo.setElderlyId(elderly.getId());
        vo.setElderlyName(elderly.getName());
        if (participation == null && assistRequested) {
            vo.setParticipationStatus("assist_requested");
            vo.setParticipationStatusName("已通知护工");
        } else if (participation == null) {
            vo.setParticipationStatus("not_registered");
            vo.setParticipationStatusName("未报名");
        } else {
            vo.setParticipationStatus(participation.getStatus());
            vo.setParticipationStatusName(participationStatusName(participation.getStatus()));
        }
        return vo;
    }

    private FamilyMessageVO toFamilyMessageVO(FamilyMessage message, Elderly elderly, User sender, User receiver) {
        FamilyMessageVO vo = new FamilyMessageVO();
        vo.setId(message.getId());
        vo.setElderlyId(message.getElderlyId());
        vo.setElderlyName(elderly == null ? "" : elderly.getName());
        vo.setFamilyUserId(message.getFamilyUserId());
        vo.setFamilyName(sender == null ? "" : sender.getRealName());
        vo.setReceiverUserId(message.getReceiverUserId());
        vo.setReceiverName(receiver == null ? "" : receiver.getRealName());
        vo.setTargetType(message.getTargetType());
        vo.setTargetName(messageTargetName(message.getTargetType()));
        vo.setContent(message.getContent());
        vo.setStatus(message.getStatus());
        vo.setCreateTime(message.getCreateTime());
        return vo;
    }

    private LocalDateTime trendStart(String period) {
        LocalDateTime now = LocalDateTime.now();
        if ("day".equalsIgnoreCase(period)) {
            return now.minusDays(1);
        }
        if ("month".equalsIgnoreCase(period)) {
            return now.minusDays(30);
        }
        return now.minusDays(7);
    }

    private String healthLogStatus(HealthLog log) {
        if (log.getHeartRate() != null && (log.getHeartRate() < 55 || log.getHeartRate() > 100)) {
            return "warning";
        }
        if (log.getTemperature() != null && (log.getTemperature() < 36.0 || log.getTemperature() > 37.2)) {
            return "warning";
        }
        if (log.getBloodPressureHigh() != null && log.getBloodPressureHigh() >= 140) {
            return "warning";
        }
        if (log.getBloodOxygen() != null && log.getBloodOxygen() < 95) {
            return "warning";
        }
        return "normal";
    }

    private String heartRateTrend(Double previousHeartRate, Double currentHeartRate) {
        if (previousHeartRate == null || currentHeartRate == null) {
            return "flat";
        }
        if (currentHeartRate > previousHeartRate) {
            return "up";
        }
        if (currentHeartRate < previousHeartRate) {
            return "down";
        }
        return "flat";
    }

    private String participationStatusName(String status) {
        return Map.of(
                "registered", "已报名",
                "signed", "已签到",
                "cancelled", "已取消"
        ).getOrDefault(status, "未报名");
    }

    private String messageTargetName(String targetType) {
        return Map.of(
                "caregiver", "联系护工",
                "caregiver_reply", "护工回复"
        ).getOrDefault(targetType, "留言");
    }

    private String sosTitle(String type) {
        return Map.of(
                "fall", "老人跌倒求助",
                "pain", "身体不适求助",
                "emergency", "紧急呼叫",
                "daily", "日常协助"
        ).getOrDefault(type == null ? "" : type, "老人求助");
    }

    private String normalizeContent(String content, String fallback) {
        if (content == null || content.isBlank()) {
            if (fallback == null || fallback.isBlank()) {
                throw new CustomerException("内容不能为空");
            }
            return fallback;
        }
        String value = content.trim();
        if (value.length() > 500) {
            throw new CustomerException("内容不能超过500字");
        }
        return value;
    }

    private Integer age(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    private String genderName(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return gender == 1 ? "男" : "女";
    }

    private String shiftTypeName(String shiftType) {
        return Map.of(
                "day", "白班",
                "night", "夜班",
                "morning", "早班",
                "evening", "晚班"
        ).getOrDefault(shiftType == null ? "" : shiftType, "常规班");
    }

    private String shiftPeriod(String shiftType) {
        return Map.of(
                "day", "09:00-18:00",
                "night", "22:00-08:00",
                "morning", "07:00-15:00",
                "evening", "14:00-22:00"
        ).getOrDefault(shiftType == null ? "" : shiftType, "以当日排班为准");
    }

    private record CurrentElderly(User user, Elderly elderly) {
    }
}
