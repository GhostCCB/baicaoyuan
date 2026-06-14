package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FamilyMessageDTO {

    @NotBlank(message = "留言对象不能为空")
    private String targetType;

    @NotBlank(message = "留言内容不能为空")
    @Size(max = 500, message = "留言内容不能超过500字")
    private String content;
}
