package com.drill.subscription.dto;

import com.drill.subscription.entity.DrillPackage;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DrillPackageDTO {
    private Long id;
    private String packageNo;
    private Long canvasId;
    private String canvasName;
    private Integer startRow;
    private Integer endRow;
    private Integer drillCount;
    private BigDecimal price;
    private String status;
    private LocalDateTime createdAt;

    public static DrillPackageDTO from(DrillPackage pkg, String canvasName) {
        DrillPackageDTO dto = new DrillPackageDTO();
        dto.setId(pkg.getId());
        dto.setPackageNo(pkg.getPackageNo());
        dto.setCanvasId(pkg.getCanvasId());
        dto.setCanvasName(canvasName);
        dto.setStartRow(pkg.getStartRow());
        dto.setEndRow(pkg.getEndRow());
        dto.setDrillCount(pkg.getDrillCount());
        dto.setPrice(pkg.getPrice());
        dto.setStatus(pkg.getStatus());
        dto.setCreatedAt(pkg.getCreatedAt());
        return dto;
    }
}
