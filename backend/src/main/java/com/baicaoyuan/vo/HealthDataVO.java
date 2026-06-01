package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HealthDataVO {

    private Long id;

    private Long elderlyId;

    private String elderlyName;

    private Double heartRate;

    private Double temperature;

    private Double bloodPressureHigh;

    private Double bloodPressureLow;

    private Double bloodOxygen;

    private LocalDateTime recordTime;

    private String status;

    private String trend;
}
