package com.baicaoyuan.service;

import com.baicaoyuan.dto.CenterTaskDTO;
import com.baicaoyuan.dto.FamilyRelationDTO;
import com.baicaoyuan.dto.ScheduleDTO;
import com.baicaoyuan.dto.StaffDTO;
import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.FamilyElderlyRelation;
import com.baicaoyuan.entity.FamilyMessage;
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
import com.baicaoyuan.service.impl.CenterManagementServiceImpl;
import com.baicaoyuan.vo.FamilyMessageVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CenterManagementServiceTest {

    @Mock private UserMapper userMapper;
    @Mock private ElderlyMapper elderlyMapper;
    @Mock private ActivityMapper activityMapper;
    @Mock private HealthAlertMapper healthAlertMapper;
    @Mock private CaregiverScheduleMapper scheduleMapper;
    @Mock private CaregiverTaskMapper taskMapper;
    @Mock private FamilyElderlyRelationMapper relationMapper;
    @Mock private FamilyMessageMapper familyMessageMapper;
    @Mock private CurrentUserService currentUserService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private RealtimeNotificationService realtimeNotificationService;

    @InjectMocks
    private CenterManagementServiceImpl service;

    @Test
    void createsCaregiverInsideCurrentInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(passwordEncoder.encode("123456")).thenReturn("encoded");
        StaffDTO dto = new StaffDTO();
        dto.setUsername("nurse-li");
        dto.setRealName("李护理");

        service.createStaff(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getCenterId());
        assertEquals(RoleConstants.CAREGIVER, captor.getValue().getRole());
        assertEquals("encoded", captor.getValue().getPassword());
    }

    @Test
    void rejectsScheduleForCaregiverOutsideCurrentInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(userMapper.selectCount(any())).thenReturn(0L);
        ScheduleDTO dto = new ScheduleDTO();
        dto.setCaregiverId(90L);
        dto.setWorkDate("2026-06-05");
        dto.setShiftType("day");

        assertThrows(CustomerException.class, () -> service.createSchedule(dto));
    }

    @Test
    void createsScheduleForOwnedCaregiver() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(userMapper.selectCount(any())).thenReturn(1L);
        ScheduleDTO dto = new ScheduleDTO();
        dto.setCaregiverId(20L);
        dto.setWorkDate("2026-06-05");
        dto.setShiftType("day");

        service.createSchedule(dto);

        ArgumentCaptor<CaregiverSchedule> captor = ArgumentCaptor.forClass(CaregiverSchedule.class);
        verify(scheduleMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getCenterId());
        assertEquals("scheduled", captor.getValue().getStatus());
    }

    @Test
    void normalStaffEditKeepsTheExistingAccountStatus() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        User caregiver = new User();
        caregiver.setId(20L);
        caregiver.setUsername("caregiver");
        caregiver.setRole(RoleConstants.CAREGIVER);
        caregiver.setCenterId(10L);
        caregiver.setStatus(1);
        when(userMapper.selectOne(any())).thenReturn(caregiver);

        StaffDTO dto = new StaffDTO();
        dto.setUsername("ignored");
        dto.setRealName("护理人员");
        dto.setStatus(0);
        service.updateStaff(20L, dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertEquals(1, captor.getValue().getStatus());
    }

    @Test
    void getFamilyMessagesReturnsManagerMessagesForCurrentInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        Elderly elderly = new Elderly();
        elderly.setId(1L);
        elderly.setName("王奶奶");
        when(elderlyMapper.selectList(any())).thenReturn(List.of(elderly));
        when(familyMessageMapper.selectList(any())).thenReturn(List.of(managerMessage()));
        when(elderlyMapper.selectById(1L)).thenReturn(elderly);
        when(userMapper.selectById(8L)).thenReturn(familyUser());
        when(userMapper.selectById(4L)).thenReturn(managerUser());

        List<FamilyMessageVO> result = service.getFamilyMessages();

        assertEquals(1, result.size());
        FamilyMessageVO message = result.get(0);
        assertEquals(1L, message.getElderlyId());
        assertEquals("王奶奶", message.getElderlyName());
        assertEquals("王小明", message.getFamilyName());
        assertEquals(4L, message.getReceiverUserId());
        assertEquals("中心管理员李四", message.getReceiverName());
        assertEquals("manager", message.getTargetType());
        assertEquals("管理者", message.getTargetName());
        assertEquals("建议下月增加一次家属开放日。", message.getContent());
        assertEquals("unread", message.getReadStatus());
        assertEquals("未读", message.getReadStatusName());
        assertEquals("pending", message.getReplyStatus());
        assertEquals("待回复", message.getReplyStatusName());
        assertEquals(true, message.getRequiresReply());
        assertEquals("suggestion", message.getCategory());
        assertEquals("建议", message.getCategoryName());
        assertTrue(message.getAiReplyDraft().contains("王奶奶"));
    }

    @Test
    void replyFamilyMessageCreatesManagerReplyForFamily() {
        when(currentUserService.requireRole(RoleConstants.CENTER_ADMIN)).thenReturn(managerUser());
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(familyMessageMapper.selectOne(any())).thenReturn(managerMessage());
        when(elderlyMapper.selectCount(any())).thenReturn(1L);

        service.replyFamilyMessage(40L, "收到建议，本周例会会安排开放日方案评估。");

        ArgumentCaptor<FamilyMessage> captor = ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(captor.capture());
        FamilyMessage reply = captor.getValue();
        assertEquals(1L, reply.getElderlyId());
        assertEquals(8L, reply.getFamilyUserId());
        assertEquals(8L, reply.getReceiverUserId());
        assertEquals("manager_reply", reply.getTargetType());
        assertEquals("收到建议，本周例会会安排开放日方案评估。", reply.getContent());
        assertEquals("sent", reply.getStatus());

        ArgumentCaptor<FamilyMessage> originalCaptor = ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).updateById(originalCaptor.capture());
        assertEquals(40L, originalCaptor.getValue().getId());
        assertEquals("replied", originalCaptor.getValue().getStatus());
    }

    @Test
    void replyFamilyMessagePublishesRealtimeReplyForFamily() {
        when(currentUserService.requireRole(RoleConstants.CENTER_ADMIN)).thenReturn(managerUser());
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(familyMessageMapper.selectOne(any())).thenReturn(managerMessage());
        when(elderlyMapper.selectCount(any())).thenReturn(1L);

        service.replyFamilyMessage(40L, "收到建议，本周例会会安排开放日方案评估。");

        ArgumentCaptor<FamilyMessage> captor = ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).insert(captor.capture());
        verify(realtimeNotificationService).publishFamilyMessage(captor.getValue(), "manager_reply");
    }

    @Test
    void markFamilyMessageReadUpdatesUnreadManagerMessage() {
        when(currentUserService.requireRole(RoleConstants.CENTER_ADMIN)).thenReturn(managerUser());
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(familyMessageMapper.selectOne(any())).thenReturn(managerMessage());
        when(elderlyMapper.selectCount(any())).thenReturn(1L);

        service.markFamilyMessageRead(40L);

        ArgumentCaptor<FamilyMessage> captor = ArgumentCaptor.forClass(FamilyMessage.class);
        verify(familyMessageMapper).updateById(captor.capture());
        assertEquals(40L, captor.getValue().getId());
        assertEquals("read", captor.getValue().getStatus());
    }

    @Test
    void createsActivityTaskWithoutBindingASpecificElderlyResident() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(userMapper.selectCount(any())).thenReturn(1L);
        when(activityMapper.selectCount(any())).thenReturn(1L);
        CenterTaskDTO dto = new CenterTaskDTO();
        dto.setCaregiverId(20L);
        dto.setActivityId(7L);
        dto.setTaskType("activity_host");
        dto.setTitle("组织太极拳活动");
        dto.setDescription("提前到一楼活动厅组织老人签到和热身。");
        dto.setScheduledTime(LocalDateTime.of(2026, 6, 12, 13, 30));

        service.createTask(dto);

        ArgumentCaptor<CaregiverTask> captor = ArgumentCaptor.forClass(CaregiverTask.class);
        verify(taskMapper).insert(captor.capture());
        CaregiverTask task = captor.getValue();
        assertEquals(20L, task.getCaregiverId());
        assertEquals(7L, task.getActivityId());
        assertEquals(null, task.getElderlyId());
        assertEquals("activity_host", task.getTaskType());
        assertEquals("pending", task.getStatus());
    }

    @Test
    void createTaskPublishesRealtimeTaskChangeForCaregiver() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(userMapper.selectCount(any())).thenReturn(1L);
        when(elderlyMapper.selectCount(any())).thenReturn(1L);
        CenterTaskDTO dto = new CenterTaskDTO();
        dto.setCaregiverId(20L);
        dto.setElderlyId(1L);
        dto.setTaskType("activity_host");
        dto.setTitle("组织太极拳活动");
        dto.setScheduledTime(LocalDateTime.of(2026, 6, 12, 13, 30));

        service.createTask(dto);

        ArgumentCaptor<CaregiverTask> captor = ArgumentCaptor.forClass(CaregiverTask.class);
        verify(taskMapper).insert(captor.capture());
        verify(realtimeNotificationService).publishCaregiverTask(captor.getValue(), "created");
    }

    @Test
    void rejectsFamilyRelationWhenFamilyAccountBelongsToAnotherInstitution() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectCount(any())).thenReturn(1L);
        User family = familyUser();
        family.setCenterId(99L);
        family.setStatus(1);
        when(userMapper.selectOne(any())).thenReturn(family);
        FamilyRelationDTO dto = new FamilyRelationDTO();
        dto.setFamilyUserId(8L);
        dto.setRelation("儿子");

        assertThrows(CustomerException.class, () -> service.addFamilyRelation(1L, dto));

        verify(relationMapper, never()).insert(any(FamilyElderlyRelation.class));
    }

    @Test
    void createsFamilyRelationForOwnedElderlyAndSameInstitutionFamilyAccount() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectCount(any())).thenReturn(1L);
        User family = familyUser();
        family.setCenterId(10L);
        family.setStatus(1);
        when(userMapper.selectOne(any())).thenReturn(family);
        when(relationMapper.selectCount(any())).thenReturn(0L);
        FamilyRelationDTO dto = new FamilyRelationDTO();
        dto.setFamilyUserId(8L);
        dto.setRelation("儿子");

        service.addFamilyRelation(1L, dto);

        ArgumentCaptor<FamilyElderlyRelation> captor = ArgumentCaptor.forClass(FamilyElderlyRelation.class);
        verify(relationMapper).insert(captor.capture());
        assertEquals(1L, captor.getValue().getElderlyId());
        assertEquals(8L, captor.getValue().getFamilyUserId());
        assertEquals("儿子", captor.getValue().getRelation());
    }

    @Test
    void rejectsDuplicateFamilyRelationForTheSameElderly() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectCount(any())).thenReturn(1L);
        User family = familyUser();
        family.setCenterId(10L);
        family.setStatus(1);
        when(userMapper.selectOne(any())).thenReturn(family);
        when(relationMapper.selectCount(any())).thenReturn(1L);
        FamilyRelationDTO dto = new FamilyRelationDTO();
        dto.setFamilyUserId(8L);
        dto.setRelation("儿子");

        assertThrows(CustomerException.class, () -> service.addFamilyRelation(1L, dto));

        verify(relationMapper, never()).insert(any(FamilyElderlyRelation.class));
    }

    @Test
    void deletesOnlyFamilyRelationThatBelongsToTheSelectedElderly() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(elderlyMapper.selectCount(any())).thenReturn(1L);
        FamilyElderlyRelation relation = new FamilyElderlyRelation();
        relation.setId(30L);
        relation.setElderlyId(1L);
        relation.setFamilyUserId(8L);
        when(relationMapper.selectOne(any())).thenReturn(relation);

        service.deleteFamilyRelation(1L, 30L);

        verify(relationMapper).deleteById(30L);
    }

    private FamilyMessage managerMessage() {
        FamilyMessage message = new FamilyMessage();
        message.setId(40L);
        message.setElderlyId(1L);
        message.setFamilyUserId(8L);
        message.setReceiverUserId(4L);
        message.setTargetType("manager");
        message.setContent("建议下月增加一次家属开放日。");
        message.setStatus("sent");
        message.setCreateTime(LocalDateTime.of(2026, 6, 8, 19, 0));
        return message;
    }

    private User familyUser() {
        User user = new User();
        user.setId(8L);
        user.setRole(RoleConstants.FAMILY);
        user.setRealName("王小明");
        return user;
    }

    private User managerUser() {
        User user = new User();
        user.setId(4L);
        user.setRole(RoleConstants.CENTER_ADMIN);
        user.setRealName("中心管理员李四");
        return user;
    }
}
