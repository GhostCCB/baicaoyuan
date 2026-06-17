package com.baicaoyuan.service;

import com.baicaoyuan.entity.Announcement;
import com.baicaoyuan.vo.ElderlyVO;
import com.baicaoyuan.vo.FamilyActivityVO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.HealthDataVO;

import java.util.List;
import java.util.Map;

public interface ElderlyPortalService {

    ElderlyVO getProfile();

    HealthDataVO getRealtimeHealth();

    List<HealthDataVO> getHealthTrend(String period);

    List<FamilyActivityVO> getActivities();

    FamilyActivityVO getActivity(Long activityId);

    void signInActivity(Long activityId);

    Map<String, Object> requestActivityAssist(Long activityId);

    Map<String, Object> getCaregiver();

    Map<String, Object> sendSos(String type, String description);

    List<FamilyMessageVO> getMessages();

    FamilyMessageVO sendCaregiverMessage(String content);

    List<Announcement> getAnnouncements();
}
