package com.baicaoyuan.service;

import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthAlert;

import java.util.Map;

public interface RealtimeNotificationService {

    void publishHealthData(Long elderlyId, Map<String, Object> data);

    void publishHealthAlert(HealthAlert alert);

    void publishCaregiverTask(CaregiverTask task, String eventType);

    void publishFamilyMessage(FamilyMessage message, String eventType);
}
