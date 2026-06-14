package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("caregiver_schedule")
public class CaregiverSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long caregiverId;

    private Long centerId;

    private String workDate;

    private String shiftType;

    private LocalDateTime signInTime;

    private String signInStatus;

    private Integer lateMinutes;

    private Double signInLatitude;

    private Double signInLongitude;

    private LocalDateTime signOutTime;

    private String signOutStatus;

    private Integer earlyLeaveMinutes;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
