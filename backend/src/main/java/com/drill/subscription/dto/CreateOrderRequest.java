package com.drill.subscription.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private Long userId;

    @NotEmpty(message = "补包列表不能为空")
    private List<Long> packageIds;
}
