package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CenterTaskDTO {

    @NotNull(message = "护理人员不能为空")
    private Long caregiverId;

    private Long elderlyId;

    private Long activityId;

    @NotBlank(message = "任务类型不能为空")
    private String taskType;

    @NotBlank(message = "任务标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "计划时间不能为空")
    private LocalDateTime scheduledTime;
}
