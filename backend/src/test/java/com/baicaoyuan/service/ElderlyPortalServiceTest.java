package com.baicaoyuan.service;

import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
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
import com.baicaoyuan.service.impl.ElderlyPortalServiceImpl;
import com.baicaoyuan.vo.ElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.HealthDataVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ElderlyPortalServiceTest {

    @Mock private CurrentUserService currentUserService;
    @Mock private ElderlyMapper elderlyMapper;
    @Mock private HealthLogMapper healthLogMapper;
    @Mock private ActivityMapper activityMapper;
    @Mock private ActivitySignInMapper activitySignInMapper;
    @Mock private CaregiverTaskMapper caregiverTaskMapper;
    @Mock private CaregiverScheduleMapper scheduleMapper;
    @Mock private FamilyMessageMapper familyMessageMapper;
    @Mock private AnnouncementMapper announcementMapper;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private ElderlyPortalServiceImpl elderlyPortalService;

    @Test
    void getProfileReturnsBoundElderlyWithCaregiver() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(userMapper.selectById(3L)).thenReturn(caregiverUser());

        ElderlyVO profile = elderlyPortalService.getProfile();

        assertEquals(1L, profile.getId());
        assertEquals("王奶奶", profile.getName());
        assertEquals("女", profile.getGenderName());
        assertEquals("三楼康复区", profile.getRoomNumber());
        assertEquals("A-301-2", profile.getBedNumber());
        assertEquals("二级护理", profile.getCareLevel());
        assertEquals("张护工", profile.getCaregiverName());
        assertNotNull(profile.getAge());
    }

    @Test
    void getRealtimeHealthReturnsLatestHealthForCurrentElderly() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(healthLogMapper.selectOne(any())).thenReturn(healthLog(LocalDateTime.of(2026, 6, 8, 12, 0), 78.0));

        HealthDataVO health = elderlyPortalService.getRealtimeHealth();

        assertEquals(1L, health.getElderlyId());
        assertEquals("王奶奶", health.getElderlyName());
        assertEquals(78.0, health.getHeartRate());
        assertEquals("normal", health.getStatus());
        assertEquals("flat", health.getTrend());
    }

    @Test
    void getActivitiesReturnsParticipationStatusForCurrentElderly() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(activityMapper.selectList(any())).thenReturn(List.of(activity(20L, "园艺疗愈课")));
        when(activitySignInMapper.selectList(any())).thenReturn(List.of(signIn(20L, "registered")));
        when(caregiverTaskMapper.selectList(any())).thenReturn(List.of());

        List<FamilyActivityVO> activities = elderlyPortalService.getActivities();

        assertEquals(1, activities.size());
        assertEquals("园艺疗愈课", activities.get(0).getTitle());
        assertEquals("王奶奶", activities.get(0).getElderlyName());
        assertEquals("registered", activities.get(0).getParticipationStatus());
        assertEquals("已报名", activities.get(0).getParticipationStatusName());
    }

    @Test
    void getActivitiesShowsAssistRequestedWhenPendingCaregiverTaskExists() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(activityMapper.selectList(any())).thenReturn(List.of(activity(20L, "园艺疗愈课")));
        when(activitySignInMapper.selectList(any())).thenReturn(List.of());
        when(caregiverTaskMapper.selectList(any())).thenReturn(List.of(activityAssistTask(20L)));

        List<FamilyActivityVO> activities = elderlyPortalService.getActivities();

        assertEquals(1, activities.size());
        assertEquals("assist_requested", activities.get(0).getParticipationStatus());
        assertEquals("已通知护工", activities.get(0).getParticipationStatusName());
    }

    @Test
    void requestActivityAssistCreatesCaregiverTaskForPrimaryCaregiver() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(activityMapper.selectOne(any())).thenReturn(activity(20L, "园艺疗愈课"));

        Map<String, Object> result = elderlyPortalService.requestActivityAssist(20L);

        ArgumentCaptor<CaregiverTask> captor = ArgumentCaptor.forClass(CaregiverTask.class);
        verify(caregiverTaskMapper).insert(captor.capture());
        CaregiverTask task = captor.getValue();
        assertEquals(3L, task.getCaregiverId());
        assertEquals(1L, task.getElderlyId());
        assertEquals(20L, task.getActivityId());
        assertEquals("activity_assist", task.getTaskType());
        assertEquals("pending", task.getStatus());
        assertTrue(task.getTitle().contains("园艺疗愈课"));
        assertEquals(LocalDateTime.of(2026, 6, 9, 14, 0), task.getScheduledTime());
        assertEquals("已通知护工协助您参加活动", result.get("message"));
    }

    @Test
    void requestActivityAssistDoesNotDuplicatePendingCaregiverTask() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(activityMapper.selectOne(any())).thenReturn(activity(20L, "园艺疗愈课"));
        when(caregiverTaskMapper.selectOne(any())).thenReturn(activityAssistTask(20L));

        Map<String, Object> result = elderlyPortalService.requestActivityAssist(20L);

        verify(caregiverTaskMapper, never()).insert(any(CaregiverTask.class));
        assertEquals("已通知护工协助您参加活动", result.get("message"));
        assertEquals(70L, result.get("taskId"));
    }

    @Test
    void sendSosCreatesUrgentCaregiverTask() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());

        Map<String, Object> result = elderlyPortalService.sendSos("fall", "卫生间摔倒，需要协助");

        ArgumentCaptor<CaregiverTask> captor = ArgumentCaptor.forClass(CaregiverTask.class);
        verify(caregiverTaskMapper).insert(captor.capture());
        CaregiverTask task = captor.getValue();
        assertEquals(3L, task.getCaregiverId());
        assertEquals(1L, task.getElderlyId());
        assertEquals("health_check", task.getTaskType());
        assertEquals("pending", task.getStatus());
        assertTrue(task.getTitle().contains("跌倒"));
        assertTrue(task.getDescription().contains("卫生间摔倒"));
        assertEquals("已通知当班护工，请保持在安全位置等待协助", result.get("message"));
    }

    @Test
    void sendCaregiverMessageUsesExistingMessageModel() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());

        elderlyPortalService.sendCaregiverMessage("今天午餐后想去花园散步，请帮我安排一下。");

        ArgumentCaptor<FamilyMessage> captor = ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(captor.capture());
        FamilyMessage message = captor.getValue();
        assertEquals(1L, message.getElderlyId());
        assertEquals(6L, message.getFamilyUserId());
        assertEquals(3L, message.getReceiverUserId());
        assertEquals("caregiver", message.getTargetType());
        assertEquals("sent", message.getStatus());
        assertTrue(message.getContent().contains("今天午餐后"));
    }

    @Test
    void getCaregiverIncludesTodayShiftInformation() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(elderly());
        when(userMapper.selectById(3L)).thenReturn(caregiverUser());
        when(scheduleMapper.selectOne(any())).thenReturn(schedule());

        Map<String, Object> caregiver = elderlyPortalService.getCaregiver();

        assertEquals(3L, caregiver.get("id"));
        assertEquals("张护工", caregiver.get("name"));
        assertEquals("13900000003", caregiver.get("phone"));
        assertEquals("白班", caregiver.get("shiftTypeName"));
        assertEquals("09:00-18:00", caregiver.get("shiftPeriod"));
    }

    @Test
    void currentElderlyMustBeBoundToOwnAccount() {
        when(currentUserService.requireRole(RoleConstants.ELDERLY)).thenReturn(elderlyUser());
        when(elderlyMapper.selectOne(any())).thenReturn(null);

        assertThrows(CustomerException.class, () -> elderlyPortalService.getProfile());
    }

    private User elderlyUser() {
        User user = new User();
        user.setId(6L);
        user.setUsername("elderly");
        user.setRealName("王奶奶");
        user.setRole(RoleConstants.ELDERLY);
        user.setCenterId(1L);
        user.setStatus(1);
        return user;
    }

    private User caregiverUser() {
        User user = new User();
        user.setId(3L);
        user.setUsername("caregiver");
        user.setRealName("张护工");
        user.setPhone("13900000003");
        user.setRole(RoleConstants.CAREGIVER);
        user.setCenterId(1L);
        user.setStatus(1);
        return user;
    }

    private Elderly elderly() {
        Elderly elderly = new Elderly();
        elderly.setId(1L);
        elderly.setName("王奶奶");
        elderly.setGender(2);
        elderly.setBirthDate(LocalDate.of(1944, 5, 1));
        elderly.setRoomNumber("三楼康复区");
        elderly.setBedNumber("A-301-2");
        elderly.setCareLevel("二级护理");
        elderly.setEmergencyContact("王女士");
        elderly.setEmergencyPhone("13800000001");
        elderly.setMedicalHistory("高血压");
        elderly.setAllergies("青霉素");
        elderly.setHealthStatus("normal");
        elderly.setCenterId(1L);
        elderly.setCaregiverId(3L);
        elderly.setStatus(1);
        return elderly;
    }

    private HealthLog healthLog(LocalDateTime recordTime, Double heartRate) {
        HealthLog log = new HealthLog();
        log.setId(100L);
        log.setElderlyId(1L);
        log.setHeartRate(heartRate);
        log.setTemperature(36.6);
        log.setBloodPressureHigh(128.0);
        log.setBloodPressureLow(80.0);
        log.setBloodOxygen(98.0);
        log.setRecordTime(recordTime);
        return log;
    }

    private Activity activity(Long id, String title) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setTitle(title);
        activity.setDescription("在花园中进行轻量园艺活动");
        activity.setCenterId(1L);
        activity.setLocation("阳光花园");
        activity.setStartTime(LocalDateTime.of(2026, 6, 9, 14, 0));
        activity.setEndTime(LocalDateTime.of(2026, 6, 9, 15, 0));
        activity.setMaxParticipants(12);
        activity.setCurrentParticipants(5);
        activity.setStatus("upcoming");
        return activity;
    }

    private ActivitySignIn signIn(Long activityId, String status) {
        ActivitySignIn signIn = new ActivitySignIn();
        signIn.setId(30L);
        signIn.setActivityId(activityId);
        signIn.setElderlyId(1L);
        signIn.setStatus(status);
        return signIn;
    }

    private CaregiverTask activityAssistTask(Long activityId) {
        CaregiverTask task = new CaregiverTask();
        task.setId(70L);
        task.setCaregiverId(3L);
        task.setElderlyId(1L);
        task.setActivityId(activityId);
        task.setTaskType("activity_assist");
        task.setStatus("pending");
        return task;
    }

    private CaregiverSchedule schedule() {
        CaregiverSchedule schedule = new CaregiverSchedule();
        schedule.setId(50L);
        schedule.setCaregiverId(3L);
        schedule.setCenterId(1L);
        schedule.setWorkDate(LocalDate.now().toString());
        schedule.setShiftType("day");
        schedule.setStatus("working");
        return schedule;
    }
}
