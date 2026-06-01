package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CenterDTO {

    @NotBlank(message = "中心名称不能为空")
    private String name;

    @NotBlank(message = "地址不能为空")
    private String address;

    private String contact;

    private String phone;

    private String description;
}
