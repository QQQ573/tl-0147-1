package com.drill.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProgressReportRequest {
    @NotBlank(message = "画布编号不能为空")
    private String canvasCode;

    @NotNull(message = "完成行数不能为空")
    @Positive(message = "完成行数必须为正数")
    private Integer completedRows;
}
