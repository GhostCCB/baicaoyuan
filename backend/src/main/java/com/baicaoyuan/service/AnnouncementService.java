package com.baicaoyuan.service;

import com.baicaoyuan.dto.AnnouncementDTO;
import com.baicaoyuan.entity.Announcement;

import java.util.List;

public interface AnnouncementService {

    List<Announcement> getCenterAnnouncements();

    Announcement createCenterAnnouncement(AnnouncementDTO dto);

    void updateCenterAnnouncement(Long id, AnnouncementDTO dto);

    void deleteCenterAnnouncement(Long id);

    List<Announcement> getPublishedAnnouncementsForCurrentUser();
}
