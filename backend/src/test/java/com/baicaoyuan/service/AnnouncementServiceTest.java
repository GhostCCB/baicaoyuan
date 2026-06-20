package com.baicaoyuan.service;

import com.baicaoyuan.dto.AnnouncementDTO;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.AnnouncementMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.impl.AnnouncementServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock private AnnouncementMapper announcementMapper;
    @Mock private CurrentUserService currentUserService;

    @InjectMocks
    private AnnouncementServiceImpl service;

    @Test
    void createCenterAnnouncementBindsCurrentInstitutionAndPublishesByDefault() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        AnnouncementDTO dto = announcementDto();

        service.createCenterAnnouncement(dto);

        ArgumentCaptor<Announcement> captor = ArgumentCaptor.forClass(Announcement.class);
        verify(announcementMapper).insert(captor.capture());
        Announcement announcement = captor.getValue();
        assertEquals(10L, announcement.getCenterId());
        assertEquals("端午家属开放日安排", announcement.getTitle());
        assertEquals("notice", announcement.getType());
        assertEquals("published", announcement.getStatus());
        assertEquals(3, announcement.getPriority());
        assertNotNull(announcement.getPublishTime());
        assertEquals(0, announcement.getDeleted());
    }

    @Test
    void updateCenterAnnouncementRejectsAnotherInstitutionAnnouncement() {
        when(currentUserService.requireCenterId()).thenReturn(10L);
        when(announcementMapper.selectOne(any())).thenReturn(null);

        assertThrows(CustomerException.class, () -> service.updateCenterAnnouncement(99L, announcementDto()));

        verify(announcementMapper, never()).updateById(any(Announcement.class));
    }

    @Test
    void getPublishedAnnouncementsUsesCurrentUserInstitutionContext() {
        User family = new User();
        family.setId(8L);
        family.setRole(RoleConstants.FAMILY);
        family.setCenterId(10L);
        when(currentUserService.requireCurrentUser()).thenReturn(family);
        when(announcementMapper.selectList(any())).thenReturn(List.of(publishedAnnouncement(1L)));

        List<Announcement> result = service.getPublishedAnnouncementsForCurrentUser();

        assertEquals(1, result.size());
        assertEquals("百草园今日活动安排", result.get(0).getTitle());
        verify(announcementMapper).selectList(any());
    }

    private AnnouncementDTO announcementDto() {
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setTitle("端午家属开放日安排");
        dto.setContent("本周六 9:00-11:00 开放探访，请家属提前预约。");
        dto.setType("notice");
        dto.setPriority(3);
        return dto;
    }

    private Announcement publishedAnnouncement(Long id) {
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setTitle("百草园今日活动安排");
        announcement.setContent("今日 13:30 在一楼活动厅进行午后太极。");
        announcement.setCenterId(10L);
        announcement.setType("activity");
        announcement.setStatus("published");
        announcement.setPublishTime(LocalDateTime.of(2026, 6, 15, 8, 0));
        announcement.setPriority(5);
        return announcement;
    }
}
