package com.example.biometricbackend.attendance.dto;

import lombok.Data;

@Data
public class BreakRequest {
    private String employeeId;
    private String breakType;
}
