package com.baicaoyuan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageDTO {

    @Min(value = 1, message = "页码必须大于等于1")
    private Integer current = 1;

    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer size = 10;

    private String keyword;

    private String status;

    private String startDate;

    private String endDate;
}
