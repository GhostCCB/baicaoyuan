package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_alert_read")
public class FamilyAlertRead {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyUserId;

    private Long alertId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime readTime;
}
