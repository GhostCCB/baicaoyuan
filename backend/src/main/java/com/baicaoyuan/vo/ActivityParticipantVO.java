package com.baicaoyuan.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityParticipantVO {

    private Long id;

    private Long activityId;

    private Long elderlyId;

    private String elderlyName;

    private Integer gender;

    private String roomNumber;

    private String bedNumber;

    private String careLevel;

    private String healthStatus;

    private String status;

    private String statusName;

    private LocalDateTime signInTime;

    private String remark;

    private String activitySummary;

    private String activityFeedbackImages;
}
