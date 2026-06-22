package com.drill.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "drill_packages")
public class DrillPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "package_no", nullable = false, unique = true, length = 50)
    private String packageNo;

    @Column(name = "canvas_id", nullable = false)
    private Long canvasId;

    @Column(name = "start_row", nullable = false)
    private Integer startRow;

    @Column(name = "end_row", nullable = false)
    private Integer endRow;

    @Column(name = "drill_count", nullable = false)
    private Integer drillCount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(length = 20)
    private String status = "PENDING";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = "PENDING";
    }
}
