package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("caregiver_task")
public class CaregiverTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long caregiverId;

    private Long elderlyId;

    private Long activityId;

    private String taskType;

    private String title;

    private String description;

    private LocalDateTime scheduledTime;

    private LocalDateTime completedTime;

    private String status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
