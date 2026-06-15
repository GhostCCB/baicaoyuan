package com.baicaoyuan.service.impl;

import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.HealthAlertMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.AiSuggestionService;
import com.baicaoyuan.vo.ManagementAiSuggestionVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemoAiSuggestionServiceImpl implements AiSuggestionService {

    private static final int SUGGESTION_WINDOW_DAYS = 7;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("M月d日 HH:mm");

    private final UserMapper userMapper;
    private final ElderlyMapper elderlyMapper;
    private final ActivityMapper activityMapper;
    private final HealthAlertMapper healthAlertMapper;
    private final CaregiverScheduleMapper scheduleMapper;
    private final CaregiverTaskMapper taskMapper;
    private final CurrentUserService currentUserService;

    @Override
    public ManagementAiSuggestionVO getManagementSuggestions() {
        Long centerId = currentUserService.requireCenterId();
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(SUGGESTION_WINDOW_DAYS);
        LocalDateTime startAt = today.atStartOfDay();
        LocalDateTime endAt = endDate.atTime(LocalTime.MAX);

        List<Elderly> elderlyList = elderlyMapper.selectList(new LambdaQueryWrapper<Elderly>()
                .eq(Elderly::getCenterId, centerId)
                .eq(Elderly::getStatus, 1));
        List<User> caregivers = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getCenterId, centerId)
                .eq(User::getRole, RoleConstants.CAREGIVER)
                .eq(User::getStatus, 1));
        List<HealthAlert> pendingAlerts = selectPendingAlerts(elderlyList);
        List<CaregiverSchedule> schedules = scheduleMapper.selectList(new LambdaQueryWrapper<CaregiverSchedule>()
                .eq(CaregiverSchedule::getCenterId, centerId)
                .between(CaregiverSchedule::getWorkDate, today.toString(), endDate.toString())
                .orderByAsc(CaregiverSchedule::getWorkDate));
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getCenterId, centerId)
                .between(Activity::getStartTime, startAt, endAt)
                .orderByAsc(Activity::getStartTime));
        List<CaregiverTask> pendingTasks = selectPendingTasks(caregivers);

        ManagementAiSuggestionVO result = new ManagementAiSuggestionVO();
        result.setGeneratedAt(LocalDateTime.now());
        result.setSummary(String.format(
                "当前 demo 建议基于 %d 名老人、%d 名护工、未来 %d 天 %d 条排班与 %d 场活动生成。",
                elderlyList.size(),
                caregivers.size(),
                SUGGESTION_WINDOW_DAYS,
                schedules.size(),
                activities.size()
        ));
        result.setBasis(List.of(
                "健康预警 " + pendingAlerts.size() + " 条",
                "待处理任务 " + pendingTasks.size() + " 条",
                "未来活动 " + activities.size() + " 场"
        ));
        result.setScheduleSuggestions(buildScheduleSuggestions(elderlyList, caregivers, pendingAlerts, schedules));
        result.setTaskSuggestions(buildTaskSuggestions(activities, pendingAlerts, pendingTasks, caregivers));
        return result;
    }

    private List<HealthAlert> selectPendingAlerts(List<Elderly> elderlyList) {
        List<Long> elderlyIds = elderlyList.stream().map(Elderly::getId).toList();
        if (elderlyIds.isEmpty()) {
            return List.of();
        }
        return healthAlertMapper.selectList(new LambdaQueryWrapper<HealthAlert>()
                .in(HealthAlert::getElderlyId, elderlyIds)
                .eq(HealthAlert::getStatus, "pending")
                .orderByDesc(HealthAlert::getCreateTime));
    }

    private List<CaregiverTask> selectPendingTasks(List<User> caregivers) {
        List<Long> caregiverIds = caregivers.stream().map(User::getId).toList();
        if (caregiverIds.isEmpty()) {
            return List.of();
        }
        return taskMapper.selectList(new LambdaQueryWrapper<CaregiverTask>()
                .in(CaregiverTask::getCaregiverId, caregiverIds)
                .eq(CaregiverTask::getStatus, "pending")
                .orderByAsc(CaregiverTask::getScheduledTime));
    }

    private List<ManagementAiSuggestionVO.SuggestionItem> buildScheduleSuggestions(
            List<Elderly> elderlyList,
            List<User> caregivers,
            List<HealthAlert> pendingAlerts,
            List<CaregiverSchedule> schedules
    ) {
        List<ManagementAiSuggestionVO.SuggestionItem> suggestions = new ArrayList<>();
        if (!pendingAlerts.isEmpty()) {
            suggestions.add(item(
                    "优先安排重点照护巡查",
                    alertedElderlyNames(elderlyList, pendingAlerts) + "存在未处理健康预警，需要班次上留出复查窗口。",
                    "为早班或白班护工增加健康复查与家属沟通任务，必要时安排熟悉该老人的护工跟进。",
                    "high"
            ));
        }

        long nightShiftCount = schedules.stream().filter(item -> "night".equals(item.getShiftType())).count();
        if (!elderlyList.isEmpty() && nightShiftCount == 0) {
            suggestions.add(item(
                    "补齐夜间值守覆盖",
                    "未来 " + SUGGESTION_WINDOW_DAYS + " 天暂无夜班记录，夜间突发照护响应可能不足。",
                    "至少安排 1 个夜班或备班，并把健康异常老人纳入夜间巡视清单。",
                    "normal"
            ));
        }

        if (!caregivers.isEmpty() && schedules.size() < caregivers.size()) {
            suggestions.add(item(
                    "平衡护工未来班次",
                    "当前排班数少于可用护工数，部分人员尚未进入未来一周排班。",
                    "按白班、晚班、夜班均衡分配，避免同一护工连续承担高强度班次。",
                    "normal"
            ));
        }

        if (suggestions.isEmpty()) {
            suggestions.add(item(
                    "维持当前排班节奏",
                    "未来一周排班已有基础覆盖，暂未发现需要立即调整的高风险信号。",
                    "每日复核健康预警和请假变化，保持白班与晚班交接记录完整。",
                    "low"
            ));
        }
        return suggestions;
    }

    private List<ManagementAiSuggestionVO.SuggestionItem> buildTaskSuggestions(
            List<Activity> activities,
            List<HealthAlert> pendingAlerts,
            List<CaregiverTask> pendingTasks,
            List<User> caregivers
    ) {
        List<ManagementAiSuggestionVO.SuggestionItem> suggestions = new ArrayList<>();
        if (!activities.isEmpty()) {
            Activity activity = activities.get(0);
            suggestions.add(item(
                    activity.getTitle() + "任务拆分",
                    "活动将在 " + formatActivityTime(activity) + " 开始，适合提前拆成签到、现场照护和活动后反馈。",
                    "安排一名护工负责签到，一名护工负责现场安全，并在活动结束后补充参与反馈。",
                    "normal"
            ));
        }

        if (!pendingAlerts.isEmpty()) {
            suggestions.add(item(
                    "健康预警复查任务",
                    "仍有 " + pendingAlerts.size() + " 条健康预警待处理，需要形成明确责任人。",
                    "为对应老人创建复测生命体征、联系家属或交由管理者确认的跟进任务。",
                    "high"
            ));
        }

        if (!caregivers.isEmpty() && pendingTasks.size() > caregivers.size()) {
            suggestions.add(item(
                    "压缩待处理任务池",
                    "待处理任务数高于当前可用护工数，容易造成任务延迟。",
                    "优先关闭已完成但未更新状态的任务，再把活动组织任务分配给当天在岗护工。",
                    "normal"
            ));
        }

        if (suggestions.isEmpty()) {
            suggestions.add(item(
                    "暂无新增任务拆分",
                    "当前没有活动、健康预警或任务积压触发新的 demo 建议。",
                    "保持日常健康检查、用药提醒和活动协助任务的常规派发。",
                    "low"
            ));
        }
        return suggestions;
    }

    private String alertedElderlyNames(List<Elderly> elderlyList, List<HealthAlert> alerts) {
        Set<Long> alertedIds = alerts.stream().map(HealthAlert::getElderlyId).collect(Collectors.toSet());
        Map<Long, String> names = elderlyList.stream().collect(Collectors.toMap(Elderly::getId, Elderly::getName));
        String joined = alertedIds.stream()
                .map(id -> names.getOrDefault(id, "老人" + id))
                .limit(3)
                .collect(Collectors.joining("、"));
        return joined.isBlank() ? "部分老人" : joined;
    }

    private String formatActivityTime(Activity activity) {
        if (activity.getStartTime() == null) {
            return "未来一周";
        }
        return activity.getStartTime().format(DATE_TIME_FORMATTER);
    }

    private ManagementAiSuggestionVO.SuggestionItem item(String title, String reason, String action, String priority) {
        ManagementAiSuggestionVO.SuggestionItem item = new ManagementAiSuggestionVO.SuggestionItem();
        item.setTitle(title);
        item.setReason(reason);
        item.setAction(action);
        item.setPriority(priority);
        return item;
    }
}
