package com.example.biometricbackend.attendance.dto;

import lombok.Data;

@Data
public class CheckoutRequest {
    private String employeeId;
    private String remarks;
}
