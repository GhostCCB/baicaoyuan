package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("elderly")
public class Elderly {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer gender;

    private LocalDate birthDate;

    private String idCard;

    private String phone;

    private String address;

    private String roomNumber;

    private String bedNumber;

    private String careLevel;

    private String emergencyContact;

    private String emergencyPhone;

    private String medicalHistory;

    private String allergies;

    private String healthStatus;

    private Long centerId;

    private Long caregiverId;

    private String photo;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
