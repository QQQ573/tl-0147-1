package com.drill.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BindCanvasRequest {
    @NotBlank(message = "画布编号不能为空")
    private String canvasCode;

    @NotBlank(message = "画布名称不能为空")
    private String canvasName;

    private Integer totalRows;
}
