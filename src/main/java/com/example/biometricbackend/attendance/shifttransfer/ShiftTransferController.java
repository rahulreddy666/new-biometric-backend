package com.example.biometricbackend.attendance.shifttransfer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shift-transfer")
@CrossOrigin(origins = "http://localhost:3000")
public class ShiftTransferController {

    @Autowired
    private ShiftTransferService shiftTransferService;

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> createRequest(@RequestBody ShiftTransferRequest request) {
        return ResponseEntity.ok(shiftTransferService.createRequest(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ShiftTransferRequest>> getByEmployee(@PathVariable String employeeId) {
        return ResponseEntity.ok(shiftTransferService.getRequestsByEmployee(employeeId));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ShiftTransferRequest>> getPending() {
        return ResponseEntity.ok(shiftTransferService.getPendingRequests());
    }

    @GetMapping("/all")
    public ResponseEntity<List<ShiftTransferRequest>> getAll() {
        return ResponseEntity.ok(shiftTransferService.getAllRequests());
    }

    @PutMapping("/approve/{requestId}")
    public ResponseEntity<Map<String, Object>> approve(
            @PathVariable Long requestId,
            @RequestBody(required = false) Map<String, String> body) {
        String remarks = body != null ? body.getOrDefault("adminRemarks", "") : "";
        return ResponseEntity.ok(shiftTransferService.approveRequest(requestId, remarks));
    }

    @PutMapping("/reject/{requestId}")
    public ResponseEntity<Map<String, Object>> reject(
            @PathVariable Long requestId,
            @RequestBody(required = false) Map<String, String> body) {
        String remarks = body != null ? body.getOrDefault("adminRemarks", "") : "";
        return ResponseEntity.ok(shiftTransferService.rejectRequest(requestId, remarks));
    }

    @PutMapping("/cancel/{requestId}")
    public ResponseEntity<Map<String, Object>> cancel(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(shiftTransferService.cancelRequest(requestId, body.get("requesterId")));
    }
}
