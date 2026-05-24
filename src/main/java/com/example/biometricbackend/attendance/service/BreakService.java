package com.example.biometricbackend.attendance.service;

import com.example.biometricbackend.attendance.dto.BreakRequest;
import com.example.biometricbackend.attendance.dto.BreakStatusResponse;

import java.time.LocalDate;
import java.util.Map;

public interface BreakService {

    Map<String, Object> startBreak(BreakRequest request);

    Map<String, Object> endBreak(String employeeId);

    // Returns break status for today
    BreakStatusResponse getBreakStatus(String employeeId);

    // ✅ NEW — Returns break status for any specific date (used by AdminDashboard)
    BreakStatusResponse getBreakStatusByDate(String employeeId, LocalDate date);
}