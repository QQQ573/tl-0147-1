package com.drill.subscription.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String receiverName;
    private String maskedReceiverPhone;
    private String address;
}
