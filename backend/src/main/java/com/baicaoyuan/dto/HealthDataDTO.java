package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HealthDataDTO {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    private Double heartRate;

    private Double temperature;

    private Double bloodPressureHigh;

    private Double bloodPressureLow;

    private Double bloodOxygen;
}
