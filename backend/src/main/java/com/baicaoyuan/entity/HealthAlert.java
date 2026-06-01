package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("health_alert")
public class HealthAlert {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long elderlyId;

    private String alertType;

    private String alertLevel;

    private String message;

    private Double value;

    private Double threshold;

    private String status;

    private Long handlerId;

    private String handleRemark;

    private LocalDateTime handleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
