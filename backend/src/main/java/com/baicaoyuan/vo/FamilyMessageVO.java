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

    private String readStatus;

    private String readStatusName;

    private String replyStatus;

    private String replyStatusName;

    private Boolean requiresReply;

    private String category;

    private String categoryName;

    private String aiReplyDraft;

    private LocalDateTime createTime;
}
