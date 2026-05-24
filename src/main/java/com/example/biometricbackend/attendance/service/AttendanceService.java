package com.example.biometricbackend.attendance.service;

import com.example.biometricbackend.attendance.dto.AttendanceMarkRequest;
import com.example.biometricbackend.attendance.dto.CheckoutRequest;
import com.example.biometricbackend.attendance.entity.AttendanceRecord;

import java.util.List;
import java.util.Map;

public interface AttendanceService {
    Map<String, Object> markAttendance(AttendanceMarkRequest request);
    Map<String, Object> checkOut(CheckoutRequest request);
    List<AttendanceRecord> getAttendanceHistory(String employeeId);
    Map<String, Object> getTodayAttendance(String employeeId);
    List<AttendanceRecord> getAllTodayAttendance();
    List<AttendanceRecord> getAllAttendanceHistory(); // ✅ existing
    Map<String, Object> getAttendanceSummary(String employeeId, String month, String year);

    // ✅ NEW — fetch all records between two dates (used by Select Period feature)
    List<AttendanceRecord> getAttendanceByDateRange(String fromDate, String toDate);
}