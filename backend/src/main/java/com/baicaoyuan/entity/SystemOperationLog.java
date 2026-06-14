package com.baicaoyuan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("system_operation_log")
public class SystemOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long operatorId;
    private String username;
    private String role;
    private Long centerId;
    private String action;
    private String resourceType;
    private Long resourceId;
    private String requestMethod;
    private String requestPath;
    private String result;
    private String description;
    private String clientIp;
    private LocalDateTime createTime;
}
