package com.baicaoyuan.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FamilyElderlyHealthVO {

    private Long elderlyId;

    private String name;

    private String relation;

    private String healthStatus;

    private Double heartRate;

    private Double temperature;

    private Double bloodPressureHigh;

    private Double bloodPressureLow;

    private Double bloodOxygen;

    private LocalDateTime recordTime;

    private String dataSource;
}
