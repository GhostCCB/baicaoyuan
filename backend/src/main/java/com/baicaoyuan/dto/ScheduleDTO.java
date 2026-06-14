package com.baicaoyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleDTO {

    @NotNull(message = "护理人员不能为空")
    private Long caregiverId;

    @NotBlank(message = "排班日期不能为空")
    private String workDate;

    @NotBlank(message = "班次不能为空")
    private String shiftType;
}
