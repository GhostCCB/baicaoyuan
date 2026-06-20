package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.AnnouncementDTO;
import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.AnnouncementMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.service.AnnouncementService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final CurrentUserService currentUserService;

    @Override
    public List<Announcement> getCenterAnnouncements() {
        Long centerId = currentUserService.requireCenterId();
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getCenterId, centerId)
                .orderByDesc(Announcement::getPriority)
                .orderByDesc(Announcement::getPublishTime)
                .orderByDesc(Announcement::getCreateTime));
    }

    @Override
    public Announcement createCenterAnnouncement(AnnouncementDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Announcement announcement = new Announcement();
        applyDto(announcement, dto);
        announcement.setCenterId(centerId);
        announcement.setDeleted(0);
        announcementMapper.insert(announcement);
        return announcement;
    }

    @Override
    public void updateCenterAnnouncement(Long id, AnnouncementDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Announcement announcement = requireOwnedAnnouncement(id, centerId);
        Long originalCenterId = announcement.getCenterId();
        applyDto(announcement, dto);
        announcement.setId(id);
        announcement.setCenterId(originalCenterId);
        announcementMapper.updateById(announcement);
    }

    @Override
    public void deleteCenterAnnouncement(Long id) {
        Long centerId = currentUserService.requireCenterId();
        requireOwnedAnnouncement(id, centerId);
        announcementMapper.deleteById(id);
    }

    @Override
    public List<Announcement> getPublishedAnnouncementsForCurrentUser() {
        User user = currentUserService.requireCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, "published")
                .and(query -> query.isNull(Announcement::getPublishTime).or().le(Announcement::getPublishTime, now))
                .and(query -> query.isNull(Announcement::getExpireTime).or().ge(Announcement::getExpireTime, now));
        if (user.getCenterId() == null) {
            wrapper.isNull(Announcement::getCenterId);
        } else {
            wrapper.and(query -> query.eq(Announcement::getCenterId, user.getCenterId()).or().isNull(Announcement::getCenterId));
        }
        return announcementMapper.selectList(wrapper
                .orderByDesc(Announcement::getPriority)
                .orderByDesc(Announcement::getPublishTime)
                .last("LIMIT 20"));
    }

    private Announcement requireOwnedAnnouncement(Long id, Long centerId) {
        Announcement announcement = announcementMapper.selectOne(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getId, id)
                .eq(Announcement::getCenterId, centerId));
        if (announcement == null) {
            throw new CustomerException("公告不存在或无权操作");
        }
        return announcement;
    }

    private void applyDto(Announcement announcement, AnnouncementDTO dto) {
        announcement.setTitle(dto.getTitle().trim());
        announcement.setContent(dto.getContent().trim());
        announcement.setType(normalizeText(dto.getType(), "notice"));
        announcement.setPriority(dto.getPriority() == null ? 0 : dto.getPriority());
        announcement.setStatus(normalizeStatus(dto.getStatus()));
        announcement.setExpireTime(dto.getExpireTime());
        announcement.setPublishTime(resolvePublishTime(dto.getPublishTime(), announcement.getPublishTime(), announcement.getStatus()));
    }

    private String normalizeStatus(String status) {
        String value = normalizeText(status, "published");
        if (!List.of("draft", "published", "archived").contains(value)) {
            throw new CustomerException("公告状态不正确");
        }
        return value;
    }

    private LocalDateTime resolvePublishTime(LocalDateTime requested, LocalDateTime existing, String status) {
        if (requested != null) {
            return requested;
        }
        if ("published".equals(status)) {
            return existing == null ? LocalDateTime.now() : existing;
        }
        return existing;
    }

    private String normalizeText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
