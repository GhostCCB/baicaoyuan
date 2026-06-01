package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_sign_in")
public class ActivitySignIn {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long activityId;

    private Long elderlyId;

    private LocalDateTime signInTime;

    private String status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
