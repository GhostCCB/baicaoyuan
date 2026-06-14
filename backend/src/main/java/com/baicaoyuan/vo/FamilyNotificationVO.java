package com.baicaoyuan.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FamilyNotificationVO {

    private Long id;

    private Long elderlyId;

    private String elderlyName;

    private String title;

    private String message;

    private String level;

    private String alertType;

    private Double value;

    private Double threshold;

    private Boolean read;

    private LocalDateTime createTime;
}
