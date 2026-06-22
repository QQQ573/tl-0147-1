package com.drill.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NextPackagePreview {
    private Long canvasId;
    private String canvasCode;
    private String canvasName;
    private Integer nextStartRow;
    private Integer nextEndRow;
    private Integer estimatedDrillCount;
    private LocalDate estimatedShipDate;
}
