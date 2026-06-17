package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.FamilyMessageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyAlertRead;
import com.baicaoyuan.entity.FamilyElderlyRelation;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.entity.HealthLog;
import com.baicaoyuan.entity.HealthReport;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.FamilyAlertReadMapper;
import com.baicaoyuan.mapper.FamilyElderlyRelationMapper;
import com.baicaoyuan.mapper.FamilyMessageMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.mapper.HealthReportMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.FamilyService;
import com.baicaoyuan.util.FamilyMessageViewSupport;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyElderlyHealthVO;
import com.baicaoyuan.vo.FamilyElderlyVO;
import com.baicaoyuan.vo.FamilyMessageTargetVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.FamilyNotificationVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baicaoyuan.vo.HealthReportVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FamilyServiceImpl implements FamilyService {

    private final CurrentUserService currentUserService;
    private final FamilyElderlyRelationMapper relationMapper;
    private final ElderlyMapper elderlyMapper;
    private final HealthReportMapper healthReportMapper;
    private final HealthLogMapper healthLogMapper;
    private final ActivityMapper activityMapper;
    private final ActivitySignInMapper activitySignInMapper;
    private final HealthAlertMapper healthAlertMapper;
    private final FamilyAlertReadMapper familyAlertReadMapper;
    private final FamilyMessageMapper familyMessageMapper;
    private final UserMapper userMapper;

    @Override
    public List<FamilyElderlyVO> getMyElderly() {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        List<FamilyElderlyRelation> relations = relationMapper.selectList(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getFamilyUserId, user.getId())
                        .orderByAsc(FamilyElderlyRelation::getId)
        );
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> elderlyIds = relations.stream().map(FamilyElderlyRelation::getElderlyId).toList();
        Map<Long, Elderly> elderlyMap = elderlyMapper.selectBatchIds(elderlyIds).stream()
                .collect(Collectors.toMap(Elderly::getId, Function.identity()));

        return relations.stream()
                .map(relation -> convertToFamilyElderlyVO(elderlyMap.get(relation.getElderlyId()), relation))
                .filter(item -> item != null)
                .toList();
    }

    @Override
    public FamilyElderlyHealthVO getElderlyStatus(Long elderlyId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        FamilyElderlyRelation relation = relationMapper.selectOne(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getFamilyUserId, user.getId())
                        .eq(FamilyElderlyRelation::getElderlyId, elderlyId)
        );
        if (relation == null) {
            throw new CustomerException("资源不存在或无权访问");
        }

        Elderly elderly = elderlyMapper.selectById(elderlyId);
        if (elderly == null) {
            throw new CustomerException("老人信息不存在");
        }

        HealthLog latestLog = healthLogMapper.selectOne(
                new LambdaQueryWrapper<HealthLog>()
                        .eq(HealthLog::getElderlyId, elderlyId)
                        .orderByDesc(HealthLog::getRecordTime)
                        .last("LIMIT 1")
        );
        return convertToFamilyElderlyHealthVO(elderly, relation, latestLog);
    }

    @Override
    public List<HealthReportVO> getHealthReports(Long elderlyId, String period) {
        Elderly elderly = requireRelatedElderly(elderlyId);

        LambdaQueryWrapper<HealthReport> wrapper = new LambdaQueryWrapper<HealthReport>()
                .eq(HealthReport::getElderlyId, elderlyId)
                .orderByDesc(HealthReport::getReportDate)
                .orderByDesc(HealthReport::getCreateTime);
        if (period != null && !period.isBlank()) {
            wrapper.eq(HealthReport::getPeriod, period);
        }

        return healthReportMapper.selectList(wrapper).stream()
                .map(report -> convertToHealthReportVO(report, elderly.getName()))
                .toList();
    }

    @Override
    public HealthReportVO generateHealthReport(Long elderlyId) {
        Elderly elderly = requireRelatedElderly(elderlyId);
        LocalDateTime now = LocalDateTime.now();
        List<HealthLog> recentLogs = healthLogMapper.selectList(new LambdaQueryWrapper<HealthLog>()
                .eq(HealthLog::getElderlyId, elderlyId)
                .ge(HealthLog::getRecordTime, now.minusDays(7))
                .orderByAsc(HealthLog::getRecordTime));

        HealthReport report = new HealthReport();
        report.setElderlyId(elderlyId);
        report.setPeriod("近7日健康报告");
        report.setReportDate(now);
        report.setSummary(buildDemoReportSummary(recentLogs));
        report.setAnalysis(buildDemoReportAnalysis(recentLogs));
        report.setSuggestion(buildDemoReportSuggestion(recentLogs));
        report.setAiGenerated("demo");
        report.setStatus("generated");
        report.setCreateTime(now);
        report.setUpdateTime(now);
        report.setDeleted(0);
        healthReportMapper.insert(report);

        return convertToHealthReportVO(report, elderly.getName());
    }

    @Override
    public List<HealthDataVO> getHealthTrend(Long elderlyId, String period) {
        Elderly elderly = requireRelatedElderly(elderlyId);
        LambdaQueryWrapper<HealthLog> wrapper = new LambdaQueryWrapper<HealthLog>()
                .eq(HealthLog::getElderlyId, elderlyId)
                .ge(HealthLog::getRecordTime, trendStart(period))
                .orderByAsc(HealthLog::getRecordTime);

        List<HealthLog> logs = healthLogMapper.selectList(wrapper);
        Double previousHeartRate = null;
        List<HealthDataVO> result = new java.util.ArrayList<>();
        for (HealthLog log : logs) {
            HealthDataVO vo = convertToHealthDataVO(log, elderly.getName(), previousHeartRate);
            result.add(vo);
            previousHeartRate = log.getHeartRate();
        }
        return result;
    }

    @Override
    public List<FamilyActivityVO> getActivities(Long elderlyId) {
        Elderly elderly = requireRelatedElderly(elderlyId);
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getCenterId, elderly.getCenterId())
                .in(Activity::getStatus, List.of("upcoming", "ongoing", "finished"))
                .orderByAsc(Activity::getStartTime));
        if (activities.isEmpty()) {
            return List.of();
        }

        List<Long> activityIds = activities.stream().map(Activity::getId).toList();
        Map<Long, ActivitySignIn> participationByActivity = activitySignInMapper.selectList(
                        new LambdaQueryWrapper<ActivitySignIn>()
                                .eq(ActivitySignIn::getElderlyId, elderlyId)
                                .in(ActivitySignIn::getActivityId, activityIds))
                .stream()
                .collect(Collectors.toMap(ActivitySignIn::getActivityId, Function.identity()));

        return activities.stream()
                .map(activity -> convertToFamilyActivityVO(activity, elderly, participationByActivity.get(activity.getId())))
                .toList();
    }

    @Override
    public void registerActivity(Long elderlyId, Long activityId) {
        Elderly elderly = requireRelatedElderly(elderlyId);
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || !elderly.getCenterId().equals(activity.getCenterId())) {
            throw new CustomerException("资源不存在或无权访问");
        }

        if (!"upcoming".equals(activity.getStatus()) && !"ongoing".equals(activity.getStatus())) {
            throw new CustomerException("该活动暂不可报名");
        }

        ActivitySignIn existing = findActivityParticipation(activityId, elderlyId);
        if (existing != null && !"cancelled".equals(existing.getStatus())) {
            throw new CustomerException("已报名该活动");
        }

        if (activity.getMaxParticipants() != null
                && activity.getMaxParticipants() > 0
                && activity.getCurrentParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new CustomerException("活动名额已满");
        }

        ActivitySignIn signIn = existing == null ? new ActivitySignIn() : existing;
        if (existing == null) {
            signIn.setActivityId(activityId);
            signIn.setElderlyId(elderlyId);
        }
        signIn.setSignInTime(LocalDateTime.now());
        signIn.setStatus("registered");
        signIn.setRemark("family");
        if (existing == null) {
            activitySignInMapper.insert(signIn);
        } else {
            activitySignInMapper.updateById(signIn);
        }

        activity.setCurrentParticipants((activity.getCurrentParticipants() == null ? 0 : activity.getCurrentParticipants()) + 1);
        activityMapper.updateById(activity);
    }

    @Override
    public void cancelActivity(Long elderlyId, Long activityId) {
        Elderly elderly = requireRelatedElderly(elderlyId);
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || !elderly.getCenterId().equals(activity.getCenterId())) {
            throw new CustomerException("资源不存在或无权访问");
        }

        ActivitySignIn participation = findActivityParticipation(activityId, elderlyId);
        if (participation == null || "cancelled".equals(participation.getStatus())) {
            throw new CustomerException("未报名该活动");
        }
        if ("signed".equals(participation.getStatus())) {
            throw new CustomerException("已签到活动不能取消报名");
        }

        participation.setStatus("cancelled");
        participation.setRemark("family_cancelled");
        activitySignInMapper.updateById(participation);

        int currentParticipants = activity.getCurrentParticipants() == null ? 0 : activity.getCurrentParticipants();
        activity.setCurrentParticipants(Math.max(0, currentParticipants - 1));
        activityMapper.updateById(activity);
    }

    @Override
    public List<FamilyNotificationVO> getNotifications() {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        List<FamilyElderlyVO> elderlyList = getMyElderly();
        List<Long> elderlyIds = elderlyList.stream().map(FamilyElderlyVO::getId).toList();
        if (elderlyIds.isEmpty()) {
            return List.of();
        }

        Map<Long, String> elderlyNameById = elderlyList.stream()
                .collect(Collectors.toMap(FamilyElderlyVO::getId, FamilyElderlyVO::getName));
        List<HealthAlert> alerts = healthAlertMapper.selectList(new LambdaQueryWrapper<HealthAlert>()
                .in(HealthAlert::getElderlyId, elderlyIds)
                .orderByDesc(HealthAlert::getCreateTime));
        if (alerts.isEmpty()) {
            return List.of();
        }

        List<Long> alertIds = alerts.stream().map(HealthAlert::getId).toList();
        java.util.Set<Long> readAlertIds = familyAlertReadMapper.selectList(new LambdaQueryWrapper<FamilyAlertRead>()
                        .eq(FamilyAlertRead::getFamilyUserId, user.getId())
                        .in(FamilyAlertRead::getAlertId, alertIds))
                .stream()
                .map(FamilyAlertRead::getAlertId)
                .collect(Collectors.toSet());

        return alerts.stream()
                .map(alert -> convertToFamilyNotificationVO(alert, elderlyNameById.get(alert.getElderlyId()), readAlertIds.contains(alert.getId())))
                .toList();
    }

    @Override
    public void markNotificationRead(Long notificationId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        HealthAlert alert = healthAlertMapper.selectById(notificationId);
        if (alert == null) {
            throw new CustomerException("通知不存在");
        }

        long relationCount = relationMapper.selectCount(new LambdaQueryWrapper<FamilyElderlyRelation>()
                .eq(FamilyElderlyRelation::getFamilyUserId, user.getId())
                .eq(FamilyElderlyRelation::getElderlyId, alert.getElderlyId()));
        if (relationCount == 0) {
            throw new CustomerException("资源不存在或无权访问");
        }

        long readCount = familyAlertReadMapper.selectCount(new LambdaQueryWrapper<FamilyAlertRead>()
                .eq(FamilyAlertRead::getFamilyUserId, user.getId())
                .eq(FamilyAlertRead::getAlertId, notificationId));
        if (readCount > 0) {
            return;
        }

        FamilyAlertRead read = new FamilyAlertRead();
        read.setFamilyUserId(user.getId());
        read.setAlertId(notificationId);
        read.setReadTime(LocalDateTime.now());
        familyAlertReadMapper.insert(read);
    }

    @Override
    public List<FamilyMessageTargetVO> getMessageTargets(Long elderlyId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        Elderly elderly = requireRelatedElderly(elderlyId, user);
        List<FamilyMessageTargetVO> targets = new java.util.ArrayList<>();

        User caregiver = findCaregiver(elderly);
        if (caregiver != null) {
            targets.add(convertToMessageTarget("caregiver", "联系护工", caregiver, "咨询日常护理、健康记录和活动协助情况"));
        }

        User manager = findCenterManager(elderly);
        if (manager != null) {
            targets.add(convertToMessageTarget("manager", "给管理者留言", manager, "反馈建议、服务需求和机构管理相关事项"));
        }

        return targets;
    }

    @Override
    public List<FamilyMessageVO> getMessages(Long elderlyId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        Elderly elderly = requireRelatedElderly(elderlyId, user);
        List<FamilyMessage> messages = familyMessageMapper.selectList(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getFamilyUserId, user.getId())
                .eq(FamilyMessage::getElderlyId, elderlyId)
                .orderByDesc(FamilyMessage::getCreateTime));

        return messages.stream()
                .map(message -> convertToFamilyMessageVO(message, elderly, user, userMapper.selectById(message.getReceiverUserId())))
                .toList();
    }

    @Override
    public FamilyMessageVO sendMessage(Long elderlyId, FamilyMessageDTO dto) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        Elderly elderly = requireRelatedElderly(elderlyId, user);
        String targetType = dto.getTargetType() == null ? "" : dto.getTargetType().trim();
        User receiver = resolveMessageReceiver(elderly, targetType);

        FamilyMessage message = new FamilyMessage();
        message.setElderlyId(elderlyId);
        message.setFamilyUserId(user.getId());
        message.setReceiverUserId(receiver.getId());
        message.setTargetType(targetType);
        message.setContent(dto.getContent().trim());
        message.setStatus("sent");
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(message.getCreateTime());
        message.setDeleted(0);
        familyMessageMapper.insert(message);

        return convertToFamilyMessageVO(message, elderly, user, receiver);
    }

    @Override
    public void markMessageRead(Long elderlyId, Long messageId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        requireRelatedElderly(elderlyId, user);
        FamilyMessage message = familyMessageMapper.selectOne(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, messageId)
                .eq(FamilyMessage::getElderlyId, elderlyId)
                .eq(FamilyMessage::getFamilyUserId, user.getId())
                .eq(FamilyMessage::getReceiverUserId, user.getId())
                .in(FamilyMessage::getTargetType, List.of("caregiver_reply", "manager_reply"))
                .last("LIMIT 1"));
        if (message == null) {
            throw new CustomerException("消息不存在或无权操作");
        }
        markUnreadMessageRead(message);
    }

    private Elderly requireRelatedElderly(Long elderlyId) {
        User user = currentUserService.requireRole(RoleConstants.FAMILY);
        return requireRelatedElderly(elderlyId, user);
    }

    private Elderly requireRelatedElderly(Long elderlyId, User user) {
        long relationCount = relationMapper.selectCount(
                new LambdaQueryWrapper<FamilyElderlyRelation>()
                        .eq(FamilyElderlyRelation::getFamilyUserId, user.getId())
                        .eq(FamilyElderlyRelation::getElderlyId, elderlyId)
        );
        if (relationCount == 0) {
            throw new CustomerException("资源不存在或无权访问");
        }

        Elderly elderly = elderlyMapper.selectById(elderlyId);
        if (elderly == null) {
            throw new CustomerException("老人信息不存在");
        }
        return elderly;
    }

    private User resolveMessageReceiver(Elderly elderly, String targetType) {
        if ("caregiver".equals(targetType)) {
            User caregiver = findCaregiver(elderly);
            if (caregiver == null) {
                throw new CustomerException("该老人暂未配置对应护工");
            }
            return caregiver;
        }
        if ("manager".equals(targetType)) {
            User manager = findCenterManager(elderly);
            if (manager == null) {
                throw new CustomerException("该机构暂未配置管理者账号");
            }
            return manager;
        }
        throw new CustomerException("留言对象不正确");
    }

    private ActivitySignIn findActivityParticipation(Long activityId, Long elderlyId) {
        return activitySignInMapper.selectOne(new LambdaQueryWrapper<ActivitySignIn>()
                .eq(ActivitySignIn::getActivityId, activityId)
                .eq(ActivitySignIn::getElderlyId, elderlyId)
                .last("LIMIT 1"));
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

    private User findCenterManager(Elderly elderly) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getCenterId, elderly.getCenterId())
                .eq(User::getRole, RoleConstants.CENTER_ADMIN)
                .eq(User::getStatus, 1)
                .last("LIMIT 1"));
    }

    private FamilyMessageTargetVO convertToMessageTarget(String targetType, String targetName, User receiver, String description) {
        FamilyMessageTargetVO vo = new FamilyMessageTargetVO();
        vo.setTargetType(targetType);
        vo.setTargetName(targetName);
        vo.setReceiverUserId(receiver.getId());
        vo.setReceiverName(receiver.getRealName());
        vo.setDescription(description);
        return vo;
    }

    private FamilyMessageVO convertToFamilyMessageVO(FamilyMessage message, Elderly elderly, User familyUser, User receiver) {
        FamilyMessageVO vo = new FamilyMessageVO();
        vo.setId(message.getId());
        vo.setElderlyId(message.getElderlyId());
        vo.setElderlyName(elderly.getName());
        vo.setFamilyUserId(message.getFamilyUserId());
        vo.setFamilyName(familyUser.getRealName());
        vo.setReceiverUserId(message.getReceiverUserId());
        vo.setReceiverName(receiver == null ? "" : receiver.getRealName());
        vo.setTargetType(message.getTargetType());
        vo.setTargetName(messageTargetName(message.getTargetType()));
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

    private String messageTargetName(String targetType) {
        if ("caregiver".equals(targetType)) {
            return "联系护工";
        }
        if ("manager".equals(targetType)) {
            return "给管理者留言";
        }
        if ("caregiver_reply".equals(targetType)) {
            return "护工回复";
        }
        if ("manager_reply".equals(targetType)) {
            return "管理者回复";
        }
        return "留言";
    }

    private FamilyElderlyVO convertToFamilyElderlyVO(Elderly elderly, FamilyElderlyRelation relation) {
        if (elderly == null) {
            return null;
        }

        FamilyElderlyVO vo = new FamilyElderlyVO();
        vo.setId(elderly.getId());
        vo.setName(elderly.getName());
        vo.setGender(elderly.getGender());
        vo.setHealthStatus(elderly.getHealthStatus());
        vo.setRelation(relation.getRelation());
        return vo;
    }

    private FamilyElderlyHealthVO convertToFamilyElderlyHealthVO(Elderly elderly,
                                                                 FamilyElderlyRelation relation,
                                                                 HealthLog latestLog) {
        FamilyElderlyHealthVO vo = new FamilyElderlyHealthVO();
        vo.setElderlyId(elderly.getId());
        vo.setName(elderly.getName());
        vo.setRelation(relation.getRelation());
        vo.setHealthStatus(elderly.getHealthStatus());
        if (latestLog != null) {
            vo.setHeartRate(latestLog.getHeartRate());
            vo.setTemperature(latestLog.getTemperature());
            vo.setBloodPressureHigh(latestLog.getBloodPressureHigh());
            vo.setBloodPressureLow(latestLog.getBloodPressureLow());
            vo.setBloodOxygen(latestLog.getBloodOxygen());
            vo.setRecordTime(latestLog.getRecordTime());
            vo.setDataSource(latestLog.getDataSource());
        }
        return vo;
    }

    private HealthReportVO convertToHealthReportVO(HealthReport report, String elderlyName) {
        HealthReportVO vo = new HealthReportVO();
        vo.setId(report.getId());
        vo.setElderlyId(report.getElderlyId());
        vo.setElderlyName(elderlyName);
        vo.setPeriod(report.getPeriod());
        vo.setReportDate(report.getReportDate());
        vo.setSummary(report.getSummary());
        vo.setAnalysis(report.getAnalysis());
        vo.setSuggestion(report.getSuggestion());
        vo.setAiGenerated(report.getAiGenerated());
        vo.setStatus(report.getStatus());
        vo.setCreateTime(report.getCreateTime());
        return vo;
    }

    private String buildDemoReportSummary(List<HealthLog> logs) {
        if (logs.isEmpty()) {
            return "近7日暂无设备采集数据，系统已生成待补充健康报告。";
        }

        long warningCount = logs.stream().filter(log -> "warning".equals(healthLogStatus(log))).count();
        String statusText = warningCount == 0 ? "整体平稳" : "存在需要关注的波动";
        return String.format(Locale.ROOT, "近7日共采集%d条健康数据，%s。", logs.size(), statusText);
    }

    private String buildDemoReportAnalysis(List<HealthLog> logs) {
        if (logs.isEmpty()) {
            return "当前缺少连续健康日志，暂无法形成趋势判断。";
        }

        HealthLog latest = logs.get(logs.size() - 1);
        return String.format(Locale.ROOT,
                "平均心率%s，平均体温%s，平均血氧%s，最高收缩压%s。最近一次记录时间：%s。",
                metricAverage(logs, HealthLog::getHeartRate, "次/分"),
                metricAverage(logs, HealthLog::getTemperature, "℃"),
                metricAverage(logs, HealthLog::getBloodOxygen, "%"),
                metricMax(logs, HealthLog::getBloodPressureHigh, "mmHg"),
                latest.getRecordTime());
    }

    private String buildDemoReportSuggestion(List<HealthLog> logs) {
        if (logs.isEmpty()) {
            return "建议护工或家属尽快完成一次健康数据采集，便于系统生成更准确的阶段建议。";
        }

        long warningCount = logs.stream().filter(log -> "warning".equals(healthLogStatus(log))).count();
        if (warningCount > 0) {
            return "建议关注异常指标，安排复测并保持规律作息；如连续异常，请及时联系护理人员或医生。";
        }
        return "建议继续保持当前活动与作息节奏，家属可每周查看一次报告，关注长期趋势变化。";
    }

    private String metricAverage(List<HealthLog> logs, Function<HealthLog, Double> extractor, String unit) {
        java.util.OptionalDouble average = logs.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average();
        if (average.isEmpty()) {
            return "暂无数据";
        }
        return String.format(Locale.ROOT, "%.1f%s", average.getAsDouble(), unit);
    }

    private String metricMax(List<HealthLog> logs, Function<HealthLog, Double> extractor, String unit) {
        java.util.OptionalDouble max = logs.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .max();
        if (max.isEmpty()) {
            return "暂无数据";
        }
        return String.format(Locale.ROOT, "%.1f%s", max.getAsDouble(), unit);
    }

    private HealthDataVO convertToHealthDataVO(HealthLog log, String elderlyName, Double previousHeartRate) {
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

    private FamilyActivityVO convertToFamilyActivityVO(Activity activity, Elderly elderly, ActivitySignIn participation) {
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
        vo.setSummary(activity.getSummary());
        vo.setFeedbackImages(activity.getFeedbackImages());
        vo.setElderlyId(elderly.getId());
        vo.setElderlyName(elderly.getName());
        if (participation == null) {
            vo.setParticipationStatus("not_registered");
            vo.setParticipationStatusName("未报名");
        } else {
            vo.setParticipationStatus(participation.getStatus());
            vo.setParticipationStatusName(participationStatusName(participation.getStatus()));
        }
        return vo;
    }

    private String participationStatusName(String status) {
        Map<String, String> mapping = Map.of(
                "registered", "已报名",
                "signed", "已签到",
                "cancelled", "已取消"
        );
        return mapping.getOrDefault(status, "未报名");
    }

    private FamilyNotificationVO convertToFamilyNotificationVO(HealthAlert alert, String elderlyName, boolean read) {
        FamilyNotificationVO vo = new FamilyNotificationVO();
        vo.setId(alert.getId());
        vo.setElderlyId(alert.getElderlyId());
        vo.setElderlyName(elderlyName);
        vo.setTitle(alertTitle(alert.getAlertType()));
        vo.setMessage(alert.getMessage());
        vo.setLevel(alert.getAlertLevel());
        vo.setAlertType(alert.getAlertType());
        vo.setValue(alert.getValue());
        vo.setThreshold(alert.getThreshold());
        vo.setRead(read);
        vo.setCreateTime(alert.getCreateTime());
        return vo;
    }

    private String alertTitle(String alertType) {
        Map<String, String> mapping = Map.of(
                "blood_pressure", "血压偏高",
                "heart_rate", "心率异常",
                "temperature", "体温异常",
                "blood_oxygen", "血氧异常"
        );
        return mapping.getOrDefault(alertType, "健康提醒");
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
}
