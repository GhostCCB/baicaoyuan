package com.baicaoyuan.service;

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
import com.baicaoyuan.dto.FamilyMessageDTO;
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
import com.baicaoyuan.service.impl.FamilyServiceImpl;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyElderlyHealthVO;
import com.baicaoyuan.vo.FamilyElderlyVO;
import com.baicaoyuan.vo.FamilyMessageTargetVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.FamilyNotificationVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baicaoyuan.vo.HealthReportVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FamilyServiceTest {

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private FamilyElderlyRelationMapper relationMapper;

    @Mock
    private ElderlyMapper elderlyMapper;

    @Mock
    private HealthReportMapper healthReportMapper;

    @Mock
    private HealthLogMapper healthLogMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivitySignInMapper activitySignInMapper;

    @Mock
    private HealthAlertMapper healthAlertMapper;

    @Mock
    private FamilyAlertReadMapper familyAlertReadMapper;

    @Mock
    private FamilyMessageMapper familyMessageMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private FamilyServiceImpl familyService;

    @Test
    void getMyElderlyReturnsCurrentFamilyRelations() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectList(any())).thenReturn(List.of(relation(1L, "子女"), relation(2L, "女婿")));
        when(elderlyMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(elderly(1L, "王奶奶"), elderly(2L, "李爷爷")));

        List<FamilyElderlyVO> elderlyList = familyService.getMyElderly();

        assertEquals(2, elderlyList.size());
        assertEquals("王奶奶", elderlyList.get(0).getName());
        assertEquals("子女", elderlyList.get(0).getRelation());
        assertEquals("李爷爷", elderlyList.get(1).getName());
        assertEquals("女婿", elderlyList.get(1).getRelation());
    }

    @Test
    void getHealthReportsRejectsUnrelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(0L);

        assertThrows(CustomerException.class, () -> familyService.getHealthReports(99L, null));
    }

    @Test
    void getHealthReportsReturnsLatestReportsForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(healthReportMapper.selectList(any())).thenReturn(List.of(report(10L, "本周整体状态平稳。")));

        List<HealthReportVO> reports = familyService.getHealthReports(1L, null);

        assertEquals(1, reports.size());
        assertEquals("王奶奶", reports.get(0).getElderlyName());
        assertEquals("本周整体状态平稳。", reports.get(0).getSummary());
        assertEquals("demo", reports.get(0).getAiGenerated());
    }

    @Test
    void generateHealthReportCreatesDemoReportForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(healthLogMapper.selectList(any())).thenReturn(List.of(
                healthLog(LocalDateTime.of(2026, 6, 8, 8, 0), 76.0),
                healthLog(LocalDateTime.of(2026, 6, 8, 12, 0), 82.0)
        ));

        HealthReportVO generated = familyService.generateHealthReport(1L);

        var reportCaptor = org.mockito.ArgumentCaptor.forClass(HealthReport.class);
        verify(healthReportMapper).insert(reportCaptor.capture());
        assertEquals("王奶奶", generated.getElderlyName());
        assertEquals("近7日健康报告", generated.getPeriod());
        assertEquals("demo", generated.getAiGenerated());
        assertEquals("generated", reportCaptor.getValue().getStatus());
        assertEquals("demo", reportCaptor.getValue().getAiGenerated());
        assertTrue(reportCaptor.getValue().getSummary().contains("近7日"));
        assertTrue(reportCaptor.getValue().getAnalysis().contains("平均心率"));
    }

    @Test
    void generateHealthReportCreatesDemoFallbackWhenThereAreNoDeviceLogs() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(healthLogMapper.selectList(any())).thenReturn(List.of());

        familyService.generateHealthReport(1L);

        var reportCaptor = org.mockito.ArgumentCaptor.forClass(HealthReport.class);
        verify(healthReportMapper).insert(reportCaptor.capture());
        HealthReport report = reportCaptor.getValue();
        assertEquals("demo", report.getAiGenerated());
        assertTrue(report.getSummary().contains("暂无设备采集数据"));
        assertTrue(report.getAnalysis().contains("缺少连续健康日志"));
        assertTrue(report.getSuggestion().contains("健康数据采集"));
    }

    @Test
    void generateHealthReportKeepsWarningAdviceWhenRecentLogsAreAbnormal() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        HealthLog warningLog = healthLog(LocalDateTime.of(2026, 6, 8, 12, 0), 108.0);
        warningLog.setBloodPressureHigh(145.0);
        when(healthLogMapper.selectList(any())).thenReturn(List.of(warningLog));

        familyService.generateHealthReport(1L);

        var reportCaptor = org.mockito.ArgumentCaptor.forClass(HealthReport.class);
        verify(healthReportMapper).insert(reportCaptor.capture());
        HealthReport report = reportCaptor.getValue();
        assertEquals("demo", report.getAiGenerated());
        assertTrue(report.getSummary().contains("需要关注"));
        assertTrue(report.getSuggestion().contains("安排复测"));
    }

    @Test
    void generateHealthReportRejectsUnrelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(0L);

        assertThrows(CustomerException.class, () -> familyService.generateHealthReport(99L));
    }

    @Test
    void getElderlyStatusReturnsLatestHealthDataForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectOne(any())).thenReturn(relation(1L, "子女"));
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(healthLogMapper.selectOne(any())).thenReturn(healthLog());

        FamilyElderlyHealthVO status = familyService.getElderlyStatus(1L);

        assertEquals("王奶奶", status.getName());
        assertEquals("子女", status.getRelation());
        assertEquals(78.0, status.getHeartRate());
        assertEquals(36.6, status.getTemperature());
        assertEquals(128.0, status.getBloodPressureHigh());
        assertEquals(80.0, status.getBloodPressureLow());
        assertEquals(98.0, status.getBloodOxygen());
        assertEquals(LocalDateTime.of(2026, 6, 8, 12, 0), status.getRecordTime());
    }

    @Test
    void getElderlyStatusRejectsUnrelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectOne(any())).thenReturn(null);

        assertThrows(CustomerException.class, () -> familyService.getElderlyStatus(99L));
    }

    @Test
    void getHealthTrendReturnsOrderedLogsForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(healthLogMapper.selectList(any())).thenReturn(List.of(
                healthLog(LocalDateTime.of(2026, 6, 8, 8, 0), 76.0),
                healthLog(LocalDateTime.of(2026, 6, 8, 12, 0), 82.0)
        ));

        List<HealthDataVO> trend = familyService.getHealthTrend(1L, "day");

        assertEquals(2, trend.size());
        assertEquals("王奶奶", trend.get(0).getElderlyName());
        assertEquals(76.0, trend.get(0).getHeartRate());
        assertEquals("normal", trend.get(0).getStatus());
        assertEquals("flat", trend.get(0).getTrend());
        assertEquals(82.0, trend.get(1).getHeartRate());
        assertEquals("up", trend.get(1).getTrend());
    }

    @Test
    void getHealthTrendRejectsUnrelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(0L);

        assertThrows(CustomerException.class, () -> familyService.getHealthTrend(99L, "week"));
    }

    @Test
    void getActivitiesReturnsParticipationStatusForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(activityMapper.selectList(any())).thenReturn(List.of(activity(20L)));
        when(activitySignInMapper.selectList(any())).thenReturn(List.of(activitySignIn(20L, 1L, "registered")));

        List<FamilyActivityVO> activities = familyService.getActivities(1L);

        assertEquals(1, activities.size());
        assertEquals("晨间太极", activities.get(0).getTitle());
        assertEquals("registered", activities.get(0).getParticipationStatus());
        assertEquals("已报名", activities.get(0).getParticipationStatusName());
    }

    @Test
    void registerActivityCreatesParticipationForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(activityMapper.selectById(20L)).thenReturn(activity(20L));

        familyService.registerActivity(1L, 20L);

        var signInCaptor = org.mockito.ArgumentCaptor.forClass(ActivitySignIn.class);
        verify(activitySignInMapper).insert(signInCaptor.capture());
        assertEquals(20L, signInCaptor.getValue().getActivityId());
        assertEquals(1L, signInCaptor.getValue().getElderlyId());
        assertEquals("registered", signInCaptor.getValue().getStatus());
        verify(activityMapper).updateById(any(Activity.class));
    }

    @Test
    void cancelActivityMarksRegistrationCancelledAndDecrementsParticipants() {
        Activity activity = activity(20L);
        ActivitySignIn signIn = activitySignIn(20L, 1L, "registered");
        signIn.setId(88L);
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(activityMapper.selectById(20L)).thenReturn(activity);
        when(activitySignInMapper.selectOne(any())).thenReturn(signIn);

        familyService.cancelActivity(1L, 20L);

        var signInCaptor = org.mockito.ArgumentCaptor.forClass(ActivitySignIn.class);
        verify(activitySignInMapper).updateById(signInCaptor.capture());
        assertEquals("cancelled", signInCaptor.getValue().getStatus());
        assertEquals("family_cancelled", signInCaptor.getValue().getRemark());

        var activityCaptor = org.mockito.ArgumentCaptor.forClass(Activity.class);
        verify(activityMapper).updateById(activityCaptor.capture());
        assertEquals(11, activityCaptor.getValue().getCurrentParticipants());
    }

    @Test
    void registerActivityReactivatesCancelledParticipation() {
        Activity activity = activity(20L);
        ActivitySignIn signIn = activitySignIn(20L, 1L, "cancelled");
        signIn.setId(88L);
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(activityMapper.selectById(20L)).thenReturn(activity);
        when(activitySignInMapper.selectOne(any())).thenReturn(signIn);

        familyService.registerActivity(1L, 20L);

        var signInCaptor = org.mockito.ArgumentCaptor.forClass(ActivitySignIn.class);
        verify(activitySignInMapper).updateById(signInCaptor.capture());
        verify(activitySignInMapper, never()).insert(any(ActivitySignIn.class));
        assertEquals("registered", signInCaptor.getValue().getStatus());
        assertEquals("family", signInCaptor.getValue().getRemark());

        var activityCaptor = org.mockito.ArgumentCaptor.forClass(Activity.class);
        verify(activityMapper).updateById(activityCaptor.capture());
        assertEquals(13, activityCaptor.getValue().getCurrentParticipants());
    }

    @Test
    void getNotificationsReturnsAlertsForRelatedElderlyWithReadState() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectList(any())).thenReturn(List.of(relation(1L, "子女")));
        when(elderlyMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(elderly(1L, "王奶奶")));
        when(healthAlertMapper.selectList(any())).thenReturn(List.of(healthAlert(30L, 1L)));
        FamilyAlertRead read = new FamilyAlertRead();
        read.setAlertId(30L);
        when(familyAlertReadMapper.selectList(any())).thenReturn(List.of(read));

        List<FamilyNotificationVO> notifications = familyService.getNotifications();

        assertEquals(1, notifications.size());
        assertEquals(30L, notifications.get(0).getId());
        assertEquals("王奶奶", notifications.get(0).getElderlyName());
        assertEquals("血压偏高", notifications.get(0).getTitle());
        assertEquals(true, notifications.get(0).getRead());
    }

    @Test
    void markNotificationReadCreatesReadRecordForRelatedAlert() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(healthAlertMapper.selectById(30L)).thenReturn(healthAlert(30L, 1L));
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(familyAlertReadMapper.selectCount(any())).thenReturn(0L);

        familyService.markNotificationRead(30L);

        var readCaptor = org.mockito.ArgumentCaptor.forClass(FamilyAlertRead.class);
        verify(familyAlertReadMapper).insert(readCaptor.capture());
        assertEquals(2L, readCaptor.getValue().getFamilyUserId());
        assertEquals(30L, readCaptor.getValue().getAlertId());
    }

    @Test
    void markNotificationReadRejectsUnrelatedAlert() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(healthAlertMapper.selectById(30L)).thenReturn(healthAlert(30L, 99L));
        when(relationMapper.selectCount(any())).thenReturn(0L);

        assertThrows(CustomerException.class, () -> familyService.markNotificationRead(30L));
    }

    @Test
    void getMessageTargetsReturnsCaregiverAndManagerForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(userMapper.selectById(3L)).thenReturn(user(3L, "护工张三", RoleConstants.CAREGIVER, 1L));
        when(userMapper.selectOne(any())).thenReturn(user(4L, "中心管理员李四", RoleConstants.CENTER_ADMIN, 1L));

        List<FamilyMessageTargetVO> targets = familyService.getMessageTargets(1L);

        assertEquals(2, targets.size());
        assertEquals("caregiver", targets.get(0).getTargetType());
        assertEquals("护工张三", targets.get(0).getReceiverName());
        assertEquals("manager", targets.get(1).getTargetType());
        assertEquals("中心管理员李四", targets.get(1).getReceiverName());
    }

    @Test
    void sendMessageCreatesCaregiverMessageForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(userMapper.selectById(3L)).thenReturn(user(3L, "护工张三", RoleConstants.CAREGIVER, 1L));

        FamilyMessageVO message = familyService.sendMessage(1L, messageDTO("caregiver", "想了解今天的护理情况"));

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(messageCaptor.capture());
        assertEquals(1L, messageCaptor.getValue().getElderlyId());
        assertEquals(2L, messageCaptor.getValue().getFamilyUserId());
        assertEquals(3L, messageCaptor.getValue().getReceiverUserId());
        assertEquals("caregiver", messageCaptor.getValue().getTargetType());
        assertEquals("想了解今天的护理情况", message.getContent());
        assertEquals("护工张三", message.getReceiverName());
    }

    @Test
    void sendMessageCreatesManagerMessageForRelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(userMapper.selectOne(any())).thenReturn(user(4L, "中心管理员李四", RoleConstants.CENTER_ADMIN, 1L));

        FamilyMessageVO message = familyService.sendMessage(1L, messageDTO("manager", "希望增加一次康复活动"));

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(messageCaptor.capture());
        assertEquals(4L, messageCaptor.getValue().getReceiverUserId());
        assertEquals("manager", messageCaptor.getValue().getTargetType());
        assertEquals("中心管理员李四", message.getReceiverName());
    }

    @Test
    void getMessagesReturnsConversationStatusFieldsForFamily() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(familyMessageMapper.selectList(any())).thenReturn(List.of(familyReplyMessage()));
        when(userMapper.selectById(2L)).thenReturn(familyUser());

        List<FamilyMessageVO> messages = familyService.getMessages(1L);

        assertEquals(1, messages.size());
        FamilyMessageVO message = messages.get(0);
        assertEquals("caregiver_reply", message.getTargetType());
        assertEquals("unread", message.getReadStatus());
        assertEquals("未读", message.getReadStatusName());
        assertEquals("replied", message.getReplyStatus());
        assertEquals("已回复", message.getReplyStatusName());
        assertEquals(false, message.getRequiresReply());
    }

    @Test
    void markMessageReadUpdatesUnreadReplyForCurrentFamily() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶"));
        when(familyMessageMapper.selectOne(any())).thenReturn(familyReplyMessage());

        familyService.markMessageRead(1L, 31L);

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).updateById(messageCaptor.capture());
        assertEquals(31L, messageCaptor.getValue().getId());
        assertEquals("read", messageCaptor.getValue().getStatus());
    }

    @Test
    void sendMessageRejectsUnrelatedElderly() {
        when(currentUserService.requireRole(RoleConstants.FAMILY)).thenReturn(familyUser());
        when(relationMapper.selectCount(any())).thenReturn(0L);

        assertThrows(CustomerException.class, () -> familyService.sendMessage(99L, messageDTO("caregiver", "测试")));
    }

    private User familyUser() {
        User user = new User();
        user.setId(2L);
        user.setRealName("测试家属");
        user.setRole(RoleConstants.FAMILY);
        return user;
    }

    private FamilyElderlyRelation relation(Long elderlyId, String relation) {
        FamilyElderlyRelation item = new FamilyElderlyRelation();
        item.setElderlyId(elderlyId);
        item.setRelation(relation);
        return item;
    }

    private Elderly elderly(Long id, String name) {
        Elderly item = new Elderly();
        item.setId(id);
        item.setName(name);
        item.setHealthStatus("normal");
        item.setCenterId(1L);
        item.setCaregiverId(3L);
        return item;
    }

    private User user(Long id, String realName, String role, Long centerId) {
        User user = new User();
        user.setId(id);
        user.setRealName(realName);
        user.setRole(role);
        user.setCenterId(centerId);
        user.setStatus(1);
        return user;
    }

    private FamilyMessageDTO messageDTO(String targetType, String content) {
        FamilyMessageDTO dto = new FamilyMessageDTO();
        dto.setTargetType(targetType);
        dto.setContent(content);
        return dto;
    }

    private FamilyMessage familyReplyMessage() {
        FamilyMessage message = new FamilyMessage();
        message.setId(31L);
        message.setElderlyId(1L);
        message.setFamilyUserId(2L);
        message.setReceiverUserId(2L);
        message.setTargetType("caregiver_reply");
        message.setContent("今天状态平稳。");
        message.setStatus("sent");
        message.setCreateTime(LocalDateTime.of(2026, 6, 11, 10, 0));
        return message;
    }

    private Activity activity(Long id) {
        Activity item = new Activity();
        item.setId(id);
        item.setTitle("晨间太极");
        item.setDescription("舒展身体，稳定呼吸。");
        item.setCenterId(1L);
        item.setLocation("一楼活动厅");
        item.setStartTime(LocalDateTime.of(2026, 6, 10, 9, 0));
        item.setEndTime(LocalDateTime.of(2026, 6, 10, 10, 0));
        item.setMaxParticipants(30);
        item.setCurrentParticipants(12);
        item.setStatus("upcoming");
        return item;
    }

    private ActivitySignIn activitySignIn(Long activityId, Long elderlyId, String status) {
        ActivitySignIn item = new ActivitySignIn();
        item.setActivityId(activityId);
        item.setElderlyId(elderlyId);
        item.setStatus(status);
        item.setSignInTime(LocalDateTime.of(2026, 6, 8, 12, 0));
        return item;
    }

    private HealthAlert healthAlert(Long id, Long elderlyId) {
        HealthAlert item = new HealthAlert();
        item.setId(id);
        item.setElderlyId(elderlyId);
        item.setAlertType("blood_pressure");
        item.setAlertLevel("warning");
        item.setMessage("血压偏高");
        item.setValue(145.0);
        item.setThreshold(140.0);
        item.setStatus("pending");
        item.setCreateTime(LocalDateTime.of(2026, 6, 8, 8, 30));
        return item;
    }

    private HealthReport report(Long id, String summary) {
        HealthReport item = new HealthReport();
        item.setId(id);
        item.setElderlyId(1L);
        item.setPeriod("2026-06-01 至 2026-06-07");
        item.setReportDate(LocalDateTime.of(2026, 6, 8, 9, 0));
        item.setSummary(summary);
        item.setAnalysis("心率、体温与血氧均在正常范围内。");
        item.setSuggestion("建议保持晨间活动和规律睡眠。");
        item.setAiGenerated("demo");
        item.setStatus("generated");
        return item;
    }

    private HealthLog healthLog() {
        HealthLog item = new HealthLog();
        item.setElderlyId(1L);
        item.setHeartRate(78.0);
        item.setTemperature(36.6);
        item.setBloodPressureHigh(128.0);
        item.setBloodPressureLow(80.0);
        item.setBloodOxygen(98.0);
        item.setRecordTime(LocalDateTime.of(2026, 6, 8, 12, 0));
        item.setDataSource("demo");
        return item;
    }

    private HealthLog healthLog(LocalDateTime recordTime, Double heartRate) {
        HealthLog item = healthLog();
        item.setRecordTime(recordTime);
        item.setHeartRate(heartRate);
        return item;
    }
}
