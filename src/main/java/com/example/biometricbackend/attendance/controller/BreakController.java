package com.example.biometricbackend.attendance.controller;

import com.example.biometricbackend.attendance.dto.BreakRequest;
import com.example.biometricbackend.attendance.dto.BreakStatusResponse;
import com.example.biometricbackend.attendance.service.BreakService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Break Management Controller
 * Handles all break-related operations: start, end, status tracking
 * Supports both /api/breaks and /api/break paths for compatibility
 * ✅ ADDED: date-based break status endpoint for AdminDashboard history/yesterday views
 */
@RestController
@CrossOrigin(
    origins = {"http://localhost:3000", "http://127.0.0.1:3000"},
    allowCredentials = "true",
    allowedHeaders = "*",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    maxAge = 3600
)
public class BreakController {

    @Autowired
    private BreakService breakService;

    // ─────────────────────────────────────────────────────────────────────────
    // START BREAK
    // POST /api/breaks/start or /api/break/start
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping({"/api/breaks/start", "/api/break/start"})
    public ResponseEntity<Map<String, Object>> startBreak(@RequestBody BreakRequest request) {
        try {
            Map<String, Object> response = breakService.startBreak(request);
            boolean success = (boolean) response.getOrDefault("success", false);
            if (success) {
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error starting break: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // END BREAK
    // POST /api/breaks/end/{employeeId} or /api/break/end/{employeeId}
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping({"/api/breaks/end/{employeeId}", "/api/break/end/{employeeId}"})
    public ResponseEntity<Map<String, Object>> endBreak(@PathVariable String employeeId) {
        try {
            Map<String, Object> response = breakService.endBreak(employeeId);
            boolean success = (boolean) response.getOrDefault("success", false);
            if (success) {
                return ResponseEntity.status(HttpStatus.OK).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error ending break: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET BREAK STATUS — today only (path variable)
    // GET /api/breaks/status/{employeeId}
    // GET /api/break/status/{employeeId}
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping({"/api/breaks/status/{employeeId}", "/api/break/status/{employeeId}"})
    public ResponseEntity<BreakStatusResponse> getBreakStatus(@PathVariable String employeeId) {
        try {
            BreakStatusResponse response = breakService.getBreakStatus(employeeId);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            BreakStatusResponse errorResponse = new BreakStatusResponse();
            errorResponse.setEmployeeId(employeeId);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ✅ NEW — GET BREAK STATUS FOR A SPECIFIC DATE
    // GET /api/breaks/status/{employeeId}/date/{date}
    // GET /api/break/status/{employeeId}/date/{date}
    // date format: yyyy-MM-dd  e.g. 2026-05-19
    // Used by AdminDashboard for Yesterday and History views
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping({"/api/breaks/status/{employeeId}/date/{date}", "/api/break/status/{employeeId}/date/{date}"})
    public ResponseEntity<BreakStatusResponse> getBreakStatusByDate(
            @PathVariable String employeeId,
            @PathVariable String date) {
        try {
            LocalDate localDate = LocalDate.parse(date); // expects yyyy-MM-dd
            BreakStatusResponse response = breakService.getBreakStatusByDate(employeeId, localDate);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (DateTimeParseException e) {
            BreakStatusResponse errorResponse = new BreakStatusResponse();
            errorResponse.setEmployeeId(employeeId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            BreakStatusResponse errorResponse = new BreakStatusResponse();
            errorResponse.setEmployeeId(employeeId);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET BREAK STATUS (query parameter)
    // GET /api/breaks/status?employeeId=...
    // GET /api/break/status?employeeId=...
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping({"/api/breaks/status", "/api/break/status"})
    public ResponseEntity<BreakStatusResponse> getBreakStatusByQuery(
            @RequestParam(name = "employeeId", required = false) String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            BreakStatusResponse errorResponse = new BreakStatusResponse();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
        return getBreakStatus(employeeId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HEALTH CHECK
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping({"/api/breaks/health", "/api/break/health"})
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Break Service",
            "timestamp", System.currentTimeMillis() + ""
        ));
    }
}