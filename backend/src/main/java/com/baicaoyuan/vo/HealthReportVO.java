package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HealthReportVO {

    private Long id;

    private Long elderlyId;

    private String elderlyName;

    private String period;

    private String periodName;

    private LocalDateTime reportDate;

    private String summary;

    private String analysis;

    private String suggestion;

    private String aiGenerated;

    private String status;

    private LocalDateTime createTime;
}
