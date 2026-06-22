package com.drill.subscription.dto;

import com.drill.subscription.entity.Canvas;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CanvasProgressDTO {
    private Long id;
    private String canvasCode;
    private String canvasName;
    private Integer totalRows;
    private Integer completedRows;
    private Double progressPercent;
    private LocalDate lastReportDate;
    private String status;

    public static CanvasProgressDTO from(Canvas canvas, Integer completedRows, LocalDate lastReportDate) {
        CanvasProgressDTO dto = new CanvasProgressDTO();
        dto.setId(canvas.getId());
        dto.setCanvasCode(canvas.getCanvasCode());
        dto.setCanvasName(canvas.getCanvasName());
        dto.setTotalRows(canvas.getTotalRows());
        dto.setCompletedRows(completedRows != null ? completedRows : 0);
        dto.setProgressPercent(canvas.getTotalRows() > 0
                ? Math.round((dto.getCompletedRows() * 100.0 / canvas.getTotalRows()) * 100) / 100.0
                : 0.0);
        dto.setLastReportDate(lastReportDate);
        dto.setStatus(canvas.getStatus());
        return dto;
    }
}
