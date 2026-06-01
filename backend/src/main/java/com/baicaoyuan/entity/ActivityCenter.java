package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_center")
public class ActivityCenter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String address;

    private String contact;

    private String phone;

    private String description;

    private Integer elderlyCount;

    private Integer caregiverCount;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
