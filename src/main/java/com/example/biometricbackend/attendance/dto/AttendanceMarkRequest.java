package com.example.biometricbackend.attendance.dto;

import lombok.Data;

@Data
public class AttendanceMarkRequest {
    private String employeeId;
    private String credentialId;
    private String deviceName;
    private String shiftType;   // ✅ ADDED — was missing, so frontend's shiftType was ignored
    private String shiftId;
    private String shiftName;
    private String shiftStart;
    private String shiftEnd;
}