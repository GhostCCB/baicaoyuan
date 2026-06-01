package com.baicaoyuan.dto;

import lombok.Data;

@Data
public class PageDTO {

    private Integer current = 1;

    private Integer size = 10;

    private String keyword;

    private String status;

    private String startDate;

    private String endDate;
}
