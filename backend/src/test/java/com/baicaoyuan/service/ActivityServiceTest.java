package com.baicaoyuan.service;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Activity;
import com.baicaoyuan.entity.ActivitySignIn;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityMapper;
import com.baicaoyuan.mapper.ActivitySignInMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.impl.ActivityServiceImpl;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivitySignInMapper signInMapper;

    @Mock
    private ElderlyMapper elderlyMapper;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ActivityServiceImpl activityService;

    @Test
    void getParticipantsReturnsRegisteredAndSignedElderlyDetails() {
        when(currentUserService.requireCenterId()).thenReturn(1L);
        when(activityMapper.selectOne(any())).thenReturn(activity(20L));
        Page<ActivitySignIn> signInPage = new Page<>(1, 10, 2);
        signInPage.setRecords(List.of(
                signIn(91L, 20L, 1L, "registered"),
                signIn(92L, 20L, 2L, "signed")
        ));
        when(signInMapper.selectPage(any(), any())).thenReturn(signInPage);
        when(elderlyMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(
                elderly(1L, "王奶奶", "三楼康复区", "A-301-2", "二级护理"),
                elderly(2L, "李爷爷", "二楼照护区", "B-205-1", "一级护理")
        ));

        Page<ActivityParticipantVO> result = activityService.getParticipants(20L, new PageDTO());

        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
        assertEquals(20L, result.getRecords().get(0).getActivityId());
        assertEquals(1L, result.getRecords().get(0).getElderlyId());
        assertEquals("王奶奶", result.getRecords().get(0).getElderlyName());
        assertEquals("三楼康复区", result.getRecords().get(0).getRoomNumber());
        assertEquals("A-301-2", result.getRecords().get(0).getBedNumber());
        assertEquals("二级护理", result.getRecords().get(0).getCareLevel());
        assertEquals("registered", result.getRecords().get(0).getStatus());
        assertEquals("已报名", result.getRecords().get(0).getStatusName());
        assertEquals("已签到", result.getRecords().get(1).getStatusName());
    }

    @Test
    void getParticipantsRejectsAnotherInstitutionActivity() {
        when(currentUserService.requireCenterId()).thenReturn(1L);
        when(activityMapper.selectOne(any())).thenReturn(null);

        assertThrows(CustomerException.class, () -> activityService.getParticipants(99L, new PageDTO()));
        verify(signInMapper, never()).selectPage(any(), any());
    }

    private Activity activity(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setCenterId(1L);
        activity.setTitle("晨间太极");
        return activity;
    }

    private ActivitySignIn signIn(Long id, Long activityId, Long elderlyId, String status) {
        ActivitySignIn signIn = new ActivitySignIn();
        signIn.setId(id);
        signIn.setActivityId(activityId);
        signIn.setElderlyId(elderlyId);
        signIn.setStatus(status);
        signIn.setRemark("family");
        signIn.setSignInTime(LocalDateTime.of(2026, 6, 8, 9, 30));
        return signIn;
    }

    private Elderly elderly(Long id, String name, String roomNumber, String bedNumber, String careLevel) {
        Elderly elderly = new Elderly();
        elderly.setId(id);
        elderly.setName(name);
        elderly.setRoomNumber(roomNumber);
        elderly.setBedNumber(bedNumber);
        elderly.setCareLevel(careLevel);
        elderly.setHealthStatus("normal");
        return elderly;
    }
}
