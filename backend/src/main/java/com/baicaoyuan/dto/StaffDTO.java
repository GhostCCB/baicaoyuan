package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StaffDTO {

    @NotBlank(message = "护理人员账号不能为空")
    private String username;

    @NotBlank(message = "护理人员姓名不能为空")
    private String realName;

    private String phone;
    private String email;
    private Integer gender;
    private Integer status;
}
