package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("health_log")
public class HealthLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long elderlyId;

    private Double heartRate;

    private Double temperature;

    private Double bloodPressureHigh;

    private Double bloodPressureLow;

    private Double bloodOxygen;

    private LocalDateTime recordTime;

    private String dataSource;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
