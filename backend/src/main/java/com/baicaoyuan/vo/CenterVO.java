package com.baicaoyuan.vo;

import lombok.Data;

@Data
public class CenterVO {

    private Long id;

    private String name;

    private String address;

    private String contact;

    private String phone;

    private String description;

    private Integer elderlyCount;

    private Integer caregiverCount;

    private String status;

    private java.time.LocalDateTime createTime;
}
