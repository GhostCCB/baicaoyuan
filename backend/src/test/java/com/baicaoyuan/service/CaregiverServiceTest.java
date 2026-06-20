package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.entity.CaregiverElderlyAssignment;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthLog;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.CaregiverElderlyAssignmentMapper;
import com.baicaoyuan.mapper.CaregiverScheduleMapper;
import com.baicaoyuan.mapper.CaregiverTaskMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.FamilyMessageMapper;
import com.baicaoyuan.mapper.HealthLogMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.impl.CaregiverServiceImpl;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.TaskVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CaregiverServiceTest {

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private CaregiverTaskMapper taskMapper;

    @Mock
    private CaregiverScheduleMapper scheduleMapper;

    @Mock
    private CaregiverElderlyAssignmentMapper assignmentMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivitySignInMapper signInMapper;

    @Mock
    private ElderlyMapper elderlyMapper;

    @Mock
    private HealthLogMapper healthLogMapper;

    @Mock
    private FamilyMessageMapper familyMessageMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private RealtimeNotificationService realtimeNotificationService;

    @InjectMocks
    private CaregiverServiceImpl caregiverService;

    @Test
    void getTaskPageListReturnsOnlyCurrentCaregiverTasksWithDisplayNames() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());

        Page<CaregiverTask> taskPage = new Page<>(1, 10, 1);
        taskPage.setRecords(List.of(task(10L, 3L, 1L, "health_check", "pending")));
        when(taskMapper.selectPage(any(), any())).thenReturn(taskPage);
        when(elderlyMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(elderly(1L, "王奶奶", "normal")));

        Page<TaskVO> result = caregiverService.getTaskPageList(new PageDTO());

        assertEquals(1, result.getRecords().size());
        TaskVO task = result.getRecords().get(0);
        assertEquals(3L, task.getCaregiverId());
        assertEquals("王奶奶", task.getElderlyName());
        assertEquals("健康检查", task.getTaskTypeName());
        assertEquals("待处理", task.getStatusName());
    }

    @Test
    void getAssignedElderlyReturnsLatestHealthStatusForCurrentCaregiver() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(assignmentMapper.selectList(any())).thenReturn(List.of(assignment(3L, 2L, "shift")));
        when(elderlyMapper.selectList(any())).thenReturn(List.of(
                elderly(1L, "王奶奶", "normal"),
                elderly(2L, "李爷爷", "attention")
        ));
        when(healthLogMapper.selectOne(any())).thenReturn(healthLog());

        List<Map<String, Object>> result = caregiverService.getAssignedElderly();

        assertEquals(2, result.size());
        Map<String, Object> elderly = result.get(0);
        assertEquals(1L, elderly.get("id"));
        assertEquals("王奶奶", elderly.get("name"));
        assertEquals("primary", elderly.get("serviceRelation"));
        assertEquals("主责护工", elderly.get("serviceRelationName"));
        assertEquals("三楼康复区", elderly.get("roomNumber"));
        assertEquals("A-301-2", elderly.get("bedNumber"));
        assertEquals("二级护理", elderly.get("careLevel"));
        assertEquals("状态平稳", elderly.get("healthStatusName"));
        assertEquals(78.0, elderly.get("heartRate"));
        assertEquals(36.6, elderly.get("temperature"));
        assertEquals("128/80", elderly.get("bloodPressure"));
        assertEquals(98.0, elderly.get("bloodOxygen"));
        assertEquals(LocalDateTime.of(2026, 6, 8, 12, 0), elderly.get("recordTime"));
    }

    @Test
    void signInUsesScheduledShiftAndMarksLate() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 9, 20).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        when(scheduleMapper.selectOne(any())).thenReturn(schedule());

        Map<String, Object> result = caregiverService.signIn(39.9042, 116.4074);

        var scheduleCaptor = org.mockito.ArgumentCaptor.forClass(CaregiverSchedule.class);
        verify(scheduleMapper).updateById(scheduleCaptor.capture());
        var schedule = scheduleCaptor.getValue();
        assertEquals(3L, schedule.getCaregiverId());
        assertEquals(1L, schedule.getCenterId());
        assertEquals(39.9042, schedule.getSignInLatitude());
        assertEquals(116.4074, schedule.getSignInLongitude());
        assertEquals("working", schedule.getStatus());
        assertEquals("late", schedule.getSignInStatus());
        assertEquals(5, schedule.getLateMinutes());
        assertEquals("late", result.get("signInStatus"));
        assertEquals(5, result.get("lateMinutes"));
    }

    @Test
    void signInCreatesTemporaryDemoShiftWhenNoScheduleExists() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 9, 10).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        when(scheduleMapper.selectOne(any())).thenReturn(null);

        Map<String, Object> result = caregiverService.signIn(39.9042, 116.4074);

        var scheduleCaptor = org.mockito.ArgumentCaptor.forClass(CaregiverSchedule.class);
        verify(scheduleMapper).insert(scheduleCaptor.capture());
        CaregiverSchedule schedule = scheduleCaptor.getValue();
        assertEquals(3L, schedule.getCaregiverId());
        assertEquals("2026-06-08", schedule.getWorkDate());
        assertEquals("day", schedule.getShiftType());
        assertEquals("working", schedule.getStatus());
        assertEquals("normal", result.get("signInStatus"));
        assertEquals(0, result.get("lateMinutes"));
    }

    @Test
    void signOutPreviewWarnsBeforeShiftEnd() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 17, 59).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        CaregiverSchedule schedule = workingSchedule();
        when(scheduleMapper.selectOne(any())).thenReturn(schedule);

        Map<String, Object> result = caregiverService.previewSignOut();

        assertEquals(true, result.get("early"));
        assertEquals(1, result.get("minutesUntilShiftEnd"));
    }

    @Test
    void signOutRejectsEarlyLeaveWithoutConfirmation() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 17, 59).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        when(scheduleMapper.selectOne(any())).thenReturn(workingSchedule());

        assertThrows(CustomerException.class, () -> caregiverService.signOut(false));
        verify(scheduleMapper, never()).updateById(any(CaregiverSchedule.class));
    }

    @Test
    void signOutRecordsConfirmedEarlyLeave() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 17, 59).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        when(scheduleMapper.selectOne(any())).thenReturn(workingSchedule());

        Map<String, Object> result = caregiverService.signOut(true);

        var scheduleCaptor = org.mockito.ArgumentCaptor.forClass(CaregiverSchedule.class);
        verify(scheduleMapper).updateById(scheduleCaptor.capture());
        assertEquals("early", scheduleCaptor.getValue().getSignOutStatus());
        assertEquals(1, scheduleCaptor.getValue().getEarlyLeaveMinutes());
        assertEquals("early", result.get("signOutStatus"));
        assertEquals(1, result.get("earlyLeaveMinutes"));
    }

    @Test
    void createTaskPersistsCurrentCaregiverAndParsedScheduleTime() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());

        caregiverService.createTask(taskDto());

        var taskCaptor = org.mockito.ArgumentCaptor.forClass(CaregiverTask.class);
        verify(taskMapper).insert(taskCaptor.capture());
        CaregiverTask task = taskCaptor.getValue();
        assertEquals(3L, task.getCaregiverId());
        assertEquals(1L, task.getElderlyId());
        assertEquals("health_check", task.getTaskType());
        assertEquals("晨间血压记录", task.getTitle());
        assertEquals(LocalDateTime.of(2026, 6, 8, 8, 30), task.getScheduledTime());
        assertEquals("pending", task.getStatus());
    }

    @Test
    void completeTaskRecordsCompletionWithServiceClockAndRemark() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        caregiverService.setClock(Clock.fixed(
                LocalDateTime.of(2026, 6, 8, 10, 15).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        ));
        when(taskMapper.selectOne(any())).thenReturn(task(10L, 3L, 1L, "health_check", "pending"));

        caregiverService.completeTask(10L, "血压复测已完成。");

        var taskCaptor = org.mockito.ArgumentCaptor.forClass(CaregiverTask.class);
        verify(taskMapper).updateById(taskCaptor.capture());
        CaregiverTask task = taskCaptor.getValue();
        assertEquals("completed", task.getStatus());
        assertEquals(LocalDateTime.of(2026, 6, 8, 10, 15), task.getCompletedTime());
        assertEquals("血压复测已完成。", task.getRemark());
    }

    @Test
    void completeTaskPublishesRealtimeTaskChangeForCaregiver() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        CaregiverTask pendingTask = task(10L, 3L, 1L, "health_check", "pending");
        when(taskMapper.selectOne(any())).thenReturn(pendingTask);

        caregiverService.completeTask(10L, "血压复测已完成。");

        verify(realtimeNotificationService).publishCaregiverTask(pendingTask, "completed");
    }

    @Test
    void completeTaskRejectsCancelledTask() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(taskMapper.selectOne(any())).thenReturn(task(10L, 3L, 1L, "health_check", "cancelled"));

        assertThrows(CustomerException.class, () -> caregiverService.completeTask(10L, "尝试恢复完成"));

        verify(taskMapper, never()).updateById(any(CaregiverTask.class));
    }

    @Test
    void cancelTaskRejectsCompletedTask() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(taskMapper.selectOne(any())).thenReturn(task(10L, 3L, 1L, "health_check", "completed"));

        assertThrows(CustomerException.class, () -> caregiverService.cancelTask(10L, "误操作取消"));

        verify(taskMapper, never()).updateById(any(CaregiverTask.class));
    }

    @Test
    void getScheduleReturnsOnlyCurrentCaregiverSchedule() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(scheduleMapper.selectList(any())).thenReturn(List.of(schedule()));

        List<Map<String, Object>> result = caregiverService.getSchedule("2026-06-08", "2026-06-14");

        assertEquals(1, result.size());
        Map<String, Object> schedule = result.get(0);
        assertEquals(50L, schedule.get("id"));
        assertEquals(3L, schedule.get("caregiverId"));
        assertEquals("2026-06-08", schedule.get("workDate"));
        assertEquals("day", schedule.get("shiftType"));
        assertEquals("scheduled", schedule.get("status"));
    }

    @Test
    void getActivityParticipantsForTaskReturnsParticipantsForOwnedActivityTask() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        CaregiverTask task = task(10L, 3L, null, "activity_host", "pending");
        task.setActivityId(20L);
        when(taskMapper.selectOne(any())).thenReturn(task);
        Page<ActivitySignIn> signInPage = new Page<>(1, 10, 1);
        signInPage.setRecords(List.of(activitySignIn(91L, 20L, 1L, "signed")));
        when(signInMapper.selectPage(any(), any())).thenReturn(signInPage);
        when(elderlyMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(elderly(1L, "王奶奶", "normal")));

        Page<ActivityParticipantVO> result = caregiverService.getActivityParticipantsForTask(10L, new PageDTO());

        assertEquals(1, result.getRecords().size());
        ActivityParticipantVO participant = result.getRecords().get(0);
        assertEquals(20L, participant.getActivityId());
        assertEquals(1L, participant.getElderlyId());
        assertEquals("王奶奶", participant.getElderlyName());
        assertEquals("已签到", participant.getStatusName());
    }

    @Test
    void getActivityParticipantsForTaskRejectsResidentTaskWithoutActivity() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(taskMapper.selectOne(any())).thenReturn(task(10L, 3L, 1L, "health_check", "pending"));

        assertThrows(CustomerException.class, () -> caregiverService.getActivityParticipantsForTask(10L, new PageDTO()));
        verify(signInMapper, never()).selectPage(any(), any());
    }

    @Test
    void getFamilyMessagesReturnsMessagesForCurrentCaregiverWithNames() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(familyMessageMapper.selectList(any())).thenReturn(List.of(familyMessage()));
        when(elderlyMapper.selectById(1L)).thenReturn(elderly(1L, "王奶奶", "normal"));
        when(userMapper.selectById(8L)).thenReturn(familyUser());

        List<FamilyMessageVO> result = caregiverService.getFamilyMessages();

        assertEquals(1, result.size());
        FamilyMessageVO message = result.get(0);
        assertEquals(1L, message.getElderlyId());
        assertEquals("王奶奶", message.getElderlyName());
        assertEquals(8L, message.getFamilyUserId());
        assertEquals("王小明", message.getFamilyName());
        assertEquals(3L, message.getReceiverUserId());
        assertEquals("caregiver", message.getTargetType());
        assertEquals("护工", message.getTargetName());
        assertEquals("想了解母亲今天康复训练情况。", message.getContent());
        assertEquals("unread", message.getReadStatus());
        assertEquals("未读", message.getReadStatusName());
        assertEquals("pending", message.getReplyStatus());
        assertEquals("待回复", message.getReplyStatusName());
        assertEquals(true, message.getRequiresReply());
        assertEquals("consultation", message.getCategory());
        assertEquals("咨询", message.getCategoryName());
        assertTrue(message.getAiReplyDraft().contains("王奶奶"));
    }

    @Test
    void replyFamilyMessageCreatesCaregiverReplyForTheSameFamilyAndElderly() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(familyMessageMapper.selectOne(any())).thenReturn(familyMessage());

        caregiverService.replyFamilyMessage(30L, "今天已完成康复训练，精神状态不错。");

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(messageCaptor.capture());
        FamilyMessage reply = messageCaptor.getValue();
        assertEquals(1L, reply.getElderlyId());
        assertEquals(8L, reply.getFamilyUserId());
        assertEquals(8L, reply.getReceiverUserId());
        assertEquals("caregiver_reply", reply.getTargetType());
        assertEquals("今天已完成康复训练，精神状态不错。", reply.getContent());
        assertEquals("sent", reply.getStatus());

        var originalCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).updateById(originalCaptor.capture());
        assertEquals(30L, originalCaptor.getValue().getId());
        assertEquals("replied", originalCaptor.getValue().getStatus());
    }

    @Test
    void replyFamilyMessagePublishesRealtimeReplyForFamily() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(familyMessageMapper.selectOne(any())).thenReturn(familyMessage());

        caregiverService.replyFamilyMessage(30L, "今天已完成康复训练，精神状态不错。");

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(messageCaptor.capture());
        verify(realtimeNotificationService).publishFamilyMessage(messageCaptor.getValue(), "caregiver_reply");
    }

    @Test
    void markFamilyMessageReadUpdatesUnreadCaregiverMessage() {
        when(currentUserService.requireRole(RoleConstants.CAREGIVER)).thenReturn(caregiverUser());
        when(familyMessageMapper.selectOne(any())).thenReturn(familyMessage());

        caregiverService.markFamilyMessageRead(30L);

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).updateById(messageCaptor.capture());
        assertEquals(30L, messageCaptor.getValue().getId());
        assertEquals("read", messageCaptor.getValue().getStatus());
    }

    private User caregiverUser() {
        User user = new User();
        user.setId(3L);
        user.setRole(RoleConstants.CAREGIVER);
        user.setCenterId(1L);
        user.setRealName("护工张三");
        return user;
    }

    private User familyUser() {
        User user = new User();
        user.setId(8L);
        user.setRole(RoleConstants.FAMILY);
        user.setRealName("王小明");
        return user;
    }

    private CaregiverTask task(Long id, Long caregiverId, Long elderlyId, String taskType, String status) {
        CaregiverTask task = new CaregiverTask();
        task.setId(id);
        task.setCaregiverId(caregiverId);
        task.setElderlyId(elderlyId);
        task.setTaskType(taskType);
        task.setTitle("晨间血压记录");
        task.setDescription("记录王奶奶晨间血压和心率。");
        task.setScheduledTime(LocalDateTime.of(2026, 6, 8, 8, 30));
        task.setStatus(status);
        task.setCreateTime(LocalDateTime.of(2026, 6, 8, 7, 30));
        return task;
    }

    private TaskDTO taskDto() {
        TaskDTO dto = new TaskDTO();
        dto.setElderlyId(1L);
        dto.setTaskType("health_check");
        dto.setTitle("晨间血压记录");
        dto.setDescription("记录王奶奶晨间血压和心率。");
        dto.setScheduledTime("2026-06-08T08:30:00");
        return dto;
    }

    private Elderly elderly(Long id, String name, String healthStatus) {
        Elderly elderly = new Elderly();
        elderly.setId(id);
        elderly.setName(name);
        elderly.setGender(2);
        elderly.setBirthDate(LocalDate.of(1943, 8, 12));
        elderly.setEmergencyContact("王小明");
        elderly.setEmergencyPhone("13900000001");
        elderly.setRoomNumber(id == 1L ? "三楼康复区" : "二楼照护区");
        elderly.setBedNumber(id == 1L ? "A-301-2" : "B-205-1");
        elderly.setCareLevel(id == 1L ? "二级护理" : "一级护理");
        elderly.setMedicalHistory("高血压病史");
        elderly.setAllergies("青霉素过敏");
        elderly.setHealthStatus(healthStatus);
        elderly.setCaregiverId(id == 1L ? 3L : 9L);
        elderly.setStatus(1);
        return elderly;
    }

    private CaregiverElderlyAssignment assignment(Long caregiverId, Long elderlyId, String assignmentType) {
        CaregiverElderlyAssignment assignment = new CaregiverElderlyAssignment();
        assignment.setCaregiverId(caregiverId);
        assignment.setElderlyId(elderlyId);
        assignment.setCenterId(1L);
        assignment.setAssignmentType(assignmentType);
        assignment.setStatus(1);
        return assignment;
    }

    private HealthLog healthLog() {
        HealthLog log = new HealthLog();
        log.setElderlyId(1L);
        log.setHeartRate(78.0);
        log.setTemperature(36.6);
        log.setBloodPressureHigh(128.0);
        log.setBloodPressureLow(80.0);
        log.setBloodOxygen(98.0);
        log.setRecordTime(LocalDateTime.of(2026, 6, 8, 12, 0));
        return log;
    }

    private CaregiverSchedule schedule() {
        CaregiverSchedule schedule = new CaregiverSchedule();
        schedule.setId(50L);
        schedule.setCaregiverId(3L);
        schedule.setCenterId(1L);
        schedule.setWorkDate("2026-06-08");
        schedule.setShiftType("day");
        schedule.setStatus("scheduled");
        return schedule;
    }

    private CaregiverSchedule workingSchedule() {
        CaregiverSchedule schedule = schedule();
        schedule.setSignInTime(LocalDateTime.of(2026, 6, 8, 9, 0));
        schedule.setStatus("working");
        return schedule;
    }

    private FamilyMessage familyMessage() {
        FamilyMessage message = new FamilyMessage();
        message.setId(30L);
        message.setElderlyId(1L);
        message.setFamilyUserId(8L);
        message.setReceiverUserId(3L);
        message.setTargetType("caregiver");
        message.setContent("想了解母亲今天康复训练情况。");
        message.setStatus("sent");
        message.setCreateTime(LocalDateTime.of(2026, 6, 8, 18, 0));
        return message;
    }

    private ActivitySignIn activitySignIn(Long id, Long activityId, Long elderlyId, String status) {
        ActivitySignIn signIn = new ActivitySignIn();
        signIn.setId(id);
        signIn.setActivityId(activityId);
        signIn.setElderlyId(elderlyId);
        signIn.setStatus(status);
        signIn.setSignInTime(LocalDateTime.of(2026, 6, 8, 14, 0));
        return signIn;
    }
}
