package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FamilyRelationDTO {

    @NotNull(message = "家属账号不能为空")
    private Long familyUserId;

    @NotBlank(message = "与老人关系不能为空")
    private String relation;
}
