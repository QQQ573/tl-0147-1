package com.drill.subscription.dto;

import lombok.Data;

@Data
public class PaymentCallbackRequest {
    private String outTradeNo;
    private String tradeStatus;
    private String totalAmount;
    private String buyerId;
    private String sign;
}
