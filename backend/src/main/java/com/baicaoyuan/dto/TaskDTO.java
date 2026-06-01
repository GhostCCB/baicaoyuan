package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskDTO {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotBlank(message = "任务类型不能为空")
    private String taskType;

    @NotBlank(message = "任务标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "计划时间不能为空")
    private String scheduledTime;
}
