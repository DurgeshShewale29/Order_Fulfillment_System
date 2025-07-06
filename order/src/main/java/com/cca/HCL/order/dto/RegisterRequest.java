package com.cca.HCL.order.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String role;

    private String adminName;
    private String adminMail;
    private String adminNumber;
    private String adminAddress;

    private String customerName;
    private String customerMail;
    private String customerNumber;
    private String customerAddress;
}
