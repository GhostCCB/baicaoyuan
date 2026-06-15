package com.baicaoyuan.service;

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
import com.baicaoyuan.service.impl.DemoAiSuggestionServiceImpl;
import com.baicaoyuan.vo.ManagementAiSuggestionVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiSuggestionServiceTest {

    @Mock private UserMapper userMapper;
    @Mock private ElderlyMapper elderlyMapper;
    @Mock private ActivityMapper activityMapper;
    @Mock private HealthAlertMapper healthAlertMapper;
    @Mock private CaregiverScheduleMapper scheduleMapper;
    @Mock private CaregiverTaskMapper taskMapper;
    @Mock private CurrentUserService currentUserService;

    @InjectMocks
    private DemoAiSuggestionServiceImpl service;

    @Test
    void buildsDemoSuggestionsFromCurrentCenterCareAndOperationsData() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectList(any())).thenReturn(List.of(elderly(1L, "王奶奶", "重点照护")));
        when(userMapper.selectList(any())).thenReturn(List.of(caregiver(20L, "护工张三")));
        when(healthAlertMapper.selectList(any())).thenReturn(List.of(healthAlert(1L, "high", "心率连续偏高")));
        when(scheduleMapper.selectList(any())).thenReturn(List.of(schedule(20L, LocalDate.now().plusDays(1), "day")));
        when(activityMapper.selectList(any())).thenReturn(List.of(activity(7L, "太极拳活动", LocalDateTime.now().plusDays(2))));
        when(taskMapper.selectList(any())).thenReturn(List.of(task(20L, "日常巡检")));

        ManagementAiSuggestionVO result = service.getManagementSuggestions();

        assertEquals("demo", result.getMode());
        assertTrue(result.getSummary().contains("1 名老人"));
        assertTrue(result.getSummary().contains("1 名护工"));
        assertTrue(result.getBasis().stream().anyMatch(item -> item.contains("健康预警 1 条")));
        assertTrue(result.getScheduleSuggestions().stream()
                .anyMatch(item -> item.getPriority().equals("high") && item.getTitle().contains("重点照护巡查")));
        assertTrue(result.getTaskSuggestions().stream()
                .anyMatch(item -> item.getTitle().contains("太极拳活动") && item.getAction().contains("签到")));
    }

    private Elderly elderly(Long id, String name, String careLevel) {
        Elderly elderly = new Elderly();
        elderly.setId(id);
        elderly.setName(name);
        elderly.setCareLevel(careLevel);
        elderly.setCenterId(10L);
        elderly.setStatus(1);
        return elderly;
    }

    private User caregiver(Long id, String realName) {
        User user = new User();
        user.setId(id);
        user.setRealName(realName);
        user.setRole(RoleConstants.CAREGIVER);
        user.setCenterId(10L);
        user.setStatus(1);
        return user;
    }

    private HealthAlert healthAlert(Long elderlyId, String alertLevel, String message) {
        HealthAlert alert = new HealthAlert();
        alert.setElderlyId(elderlyId);
        alert.setAlertLevel(alertLevel);
        alert.setMessage(message);
        alert.setStatus("pending");
        return alert;
    }

    private CaregiverSchedule schedule(Long caregiverId, LocalDate workDate, String shiftType) {
        CaregiverSchedule schedule = new CaregiverSchedule();
        schedule.setCaregiverId(caregiverId);
        schedule.setWorkDate(workDate.toString());
        schedule.setShiftType(shiftType);
        schedule.setStatus("scheduled");
        return schedule;
    }

    private Activity activity(Long id, String title, LocalDateTime startTime) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setTitle(title);
        activity.setCenterId(10L);
        activity.setLocation("一楼活动室");
        activity.setStartTime(startTime);
        activity.setEndTime(startTime.plusHours(1));
        activity.setStatus("published");
        return activity;
    }

    private CaregiverTask task(Long caregiverId, String title) {
        CaregiverTask task = new CaregiverTask();
        task.setCaregiverId(caregiverId);
        task.setTitle(title);
        task.setStatus("pending");
        return task;
    }
}
