package com.baicaoyuan.vo;

import lombok.Data;

@Data
public class FamilyMessageTargetVO {

    private String targetType;

    private String targetName;

    private Long receiverUserId;

    private String receiverName;

    private String description;
}
