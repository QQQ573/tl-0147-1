package com.drill.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "package_id", nullable = false)
    private Long packageId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}
