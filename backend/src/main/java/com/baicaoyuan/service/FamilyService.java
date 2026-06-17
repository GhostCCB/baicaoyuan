package com.baicaoyuan.service;

import com.baicaoyuan.dto.FamilyMessageDTO;
import com.baicaoyuan.vo.FamilyElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyElderlyHealthVO;
import com.baicaoyuan.vo.HealthDataVO;
import com.baicaoyuan.vo.HealthReportVO;
import com.baicaoyuan.vo.FamilyMessageTargetVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.FamilyNotificationVO;

import java.util.List;

public interface FamilyService {

    List<FamilyElderlyVO> getMyElderly();

    FamilyElderlyHealthVO getElderlyStatus(Long elderlyId);

    List<HealthDataVO> getHealthTrend(Long elderlyId, String period);

    List<HealthReportVO> getHealthReports(Long elderlyId, String period);

    HealthReportVO generateHealthReport(Long elderlyId);

    List<FamilyActivityVO> getActivities(Long elderlyId);

    void registerActivity(Long elderlyId, Long activityId);

    void cancelActivity(Long elderlyId, Long activityId);

    List<FamilyNotificationVO> getNotifications();

    void markNotificationRead(Long notificationId);

    List<FamilyMessageTargetVO> getMessageTargets(Long elderlyId);

    List<FamilyMessageVO> getMessages(Long elderlyId);

    FamilyMessageVO sendMessage(Long elderlyId, FamilyMessageDTO dto);

    void markMessageRead(Long elderlyId, Long messageId);
}
