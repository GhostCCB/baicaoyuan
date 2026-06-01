package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("family_elderly_relation")
public class FamilyElderlyRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyUserId;

    private Long elderlyId;

    private String relation;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
