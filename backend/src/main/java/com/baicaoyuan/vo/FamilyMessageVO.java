package com.baicaoyuan.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FamilyMessageVO {

    private Long id;

    private Long elderlyId;

    private String elderlyName;

    private Long familyUserId;

    private String familyName;

    private Long receiverUserId;

    private String receiverName;

    private String targetType;

    private String targetName;

    private String content;

    private String status;

    private LocalDateTime createTime;
}
