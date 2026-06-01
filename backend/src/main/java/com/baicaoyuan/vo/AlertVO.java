package com.baicaoyuan.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AlertVO {

    private Long id;

    private Long elderlyId;

    private String elderlyName;

    private String alertType;

    private String alertTypeName;

    private String alertLevel;

    private String alertLevelName;

    private String message;

    private Double value;

    private Double threshold;

    private String status;

    private String statusName;

    private Long handlerId;

    private String handlerName;

    private String handleRemark;

    private LocalDateTime handleTime;

    private LocalDateTime createTime;
}
