package com.drill.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "canvases")
public class Canvas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "canvas_code", nullable = false, unique = true, length = 50)
    private String canvasCode;

    @Column(name = "canvas_name", nullable = false, length = 100)
    private String canvasName;

    @Column(name = "total_rows", nullable = false)
    private Integer totalRows;

    @Column(name = "user_id")
    private Long userId;

    @Column(length = 20)
    private String status = "ACTIVE";

    @Column(name = "subscribed_at")
    private LocalDateTime subscribedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = "ACTIVE";
    }
}
