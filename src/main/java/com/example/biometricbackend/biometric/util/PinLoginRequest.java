package com.example.biometricbackend.biometric.util;

import lombok.Data;

@Data
public class PinLoginRequest {
    private String employeeId;
    private String pin;
}
