package com.example.biometricbackend.attendance.controller;

import com.example.biometricbackend.attendance.dto.AttendanceMarkRequest;
import com.example.biometricbackend.attendance.dto.CheckoutRequest;
import com.example.biometricbackend.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/mark")
    public ResponseEntity<Map<String, Object>> markAttendance(
            @RequestBody AttendanceMarkRequest request) {
        return ResponseEntity.ok(attendanceService.markAttendance(request));
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkOut(
            @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(attendanceService.checkOut(request));
    }

    @GetMapping("/history/{employeeId}")
    public ResponseEntity<?> getHistory(@PathVariable String employeeId) {
        return ResponseEntity.ok(attendanceService.getAttendanceHistory(employeeId));
    }

    // ✅ Returns every attendance record across all employees and all dates
    @GetMapping("/history/all")
    public ResponseEntity<?> getAllHistory() {
        return ResponseEntity.ok(attendanceService.getAllAttendanceHistory());
    }

    // ✅ NEW — GET /api/attendance/history/range?from=2025-01-01&to=2025-01-31
    // Returns all records whose attendanceDate falls within [from, to] inclusive
    @GetMapping("/history/range")
    public ResponseEntity<?> getHistoryByRange(
            @RequestParam String from,
            @RequestParam String to) {
        try {
            return ResponseEntity.ok(attendanceService.getAttendanceByDateRange(from, to));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Invalid date format. Use YYYY-MM-DD.", "details", e.getMessage())
            );
        }
    }

    // GET /api/attendance/today/{employeeId}  (path variable — kept for compatibility)
    @GetMapping("/today/{employeeId}")
    public ResponseEntity<Map<String, Object>> getTodayAttendance(
            @PathVariable String employeeId) {
        return ResponseEntity.ok(attendanceService.getTodayAttendance(employeeId));
    }

    // GET /api/attendance/today?employeeId=ABS014&shiftType=GENERAL  (query param — used by frontend)
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodayAttendanceByParam(
            @RequestParam String employeeId,
            @RequestParam(required = false) String shiftType) {
        Map<String, Object> result = attendanceService.getTodayAttendance(employeeId);
        Object recordObj = result.get("record");
        if (recordObj != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper =
                    new com.fasterxml.jackson.databind.ObjectMapper();
                mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                @SuppressWarnings("unchecked")
                Map<String, Object> flat = mapper.convertValue(recordObj, Map.class);
                if (shiftType != null) {
                    flat.put("requestedShiftType", shiftType);
                }
                return ResponseEntity.ok(flat);
            } catch (Exception e) {
                return ResponseEntity.ok(result);
            }
        }
        return ResponseEntity.ok(Map.of(
            "found", false,
            "employeeId", employeeId
        ));
    }

    @GetMapping("/today/all")
    public ResponseEntity<?> getAllTodayAttendance() {
        return ResponseEntity.ok(attendanceService.getAllTodayAttendance());
    }

    @GetMapping("/summary/{employeeId}")
    public ResponseEntity<Map<String, Object>> getSummary(
            @PathVariable String employeeId,
            @RequestParam String month,
            @RequestParam String year) {
        return ResponseEntity.ok(
            attendanceService.getAttendanceSummary(employeeId, month, year));
    }
}