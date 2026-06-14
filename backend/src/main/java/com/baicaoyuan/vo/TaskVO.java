package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskVO {

    private Long id;

    private Long caregiverId;

    private String caregiverName;

    private Long elderlyId;

    private String elderlyName;

    private Long activityId;

    private String activityTitle;

    private String activityLocation;

    private LocalDateTime activityStartTime;

    private LocalDateTime activityEndTime;

    private String taskType;

    private String taskTypeName;

    private String title;

    private String description;

    private LocalDateTime scheduledTime;

    private LocalDateTime completedTime;

    private String status;

    private String statusName;

    private String remark;

    private LocalDateTime createTime;
}
