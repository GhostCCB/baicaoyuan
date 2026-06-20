package com.baicaoyuan.service.impl;

import com.baicaoyuan.entity.CaregiverTask;
import com.baicaoyuan.entity.FamilyMessage;
import com.baicaoyuan.entity.HealthAlert;
import com.baicaoyuan.service.RealtimeNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WebSocketRealtimeNotificationServiceImpl implements RealtimeNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void publishHealthData(Long elderlyId, Map<String, Object> data) {
        if (elderlyId == null || data == null) {
            return;
        }
        messagingTemplate.convertAndSend("/topic/health/" + elderlyId, event("health_data", data));
    }

    @Override
    public void publishHealthAlert(HealthAlert alert) {
        if (alert == null || alert.getElderlyId() == null) {
            return;
        }
        messagingTemplate.convertAndSend("/topic/alerts", event("health_alert", healthAlertPayload(alert)));
    }

    @Override
    public void publishCaregiverTask(CaregiverTask task, String eventType) {
        if (task == null || task.getCaregiverId() == null) {
            return;
        }
        messagingTemplate.convertAndSend(
                "/topic/caregiver/" + task.getCaregiverId() + "/tasks",
                event(eventType, taskPayload(task))
        );
    }

    @Override
    public void publishFamilyMessage(FamilyMessage message, String eventType) {
        if (message == null || message.getFamilyUserId() == null) {
            return;
        }
        messagingTemplate.convertAndSend(
                "/topic/family/" + message.getFamilyUserId() + "/messages",
                event(eventType, messagePayload(message))
        );
    }

    private Map<String, Object> event(String eventType, Map<String, Object> data) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventType", eventType == null || eventType.isBlank() ? "updated" : eventType);
        payload.put("data", data);
        return payload;
    }

    private Map<String, Object> healthAlertPayload(HealthAlert alert) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", alert.getId());
        payload.put("elderlyId", alert.getElderlyId());
        payload.put("alertType", alert.getAlertType());
        payload.put("alertLevel", alert.getAlertLevel());
        payload.put("message", alert.getMessage());
        payload.put("value", alert.getValue());
        payload.put("threshold", alert.getThreshold());
        payload.put("status", alert.getStatus());
        payload.put("createTime", alert.getCreateTime());
        return payload;
    }

    private Map<String, Object> taskPayload(CaregiverTask task) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", task.getId());
        payload.put("caregiverId", task.getCaregiverId());
        payload.put("elderlyId", task.getElderlyId());
        payload.put("activityId", task.getActivityId());
        payload.put("taskType", task.getTaskType());
        payload.put("title", task.getTitle());
        payload.put("status", task.getStatus());
        payload.put("scheduledTime", task.getScheduledTime());
        payload.put("completedTime", task.getCompletedTime());
        payload.put("remark", task.getRemark());
        return payload;
    }

    private Map<String, Object> messagePayload(FamilyMessage message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", message.getId());
        payload.put("elderlyId", message.getElderlyId());
        payload.put("familyUserId", message.getFamilyUserId());
        payload.put("receiverUserId", message.getReceiverUserId());
        payload.put("targetType", message.getTargetType());
        payload.put("content", message.getContent());
        payload.put("status", message.getStatus());
        payload.put("createTime", message.getCreateTime());
        return payload;
    }
}
