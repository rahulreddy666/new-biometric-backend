package com.example.biometricbackend.attendance.shifttransfer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ShiftTransferService {

    @Autowired
    private ShiftTransferRepository shiftTransferRepository;

    public Map<String, Object> createRequest(ShiftTransferRequest request) {
        Map<String, Object> response = new HashMap<>();
        request.setStatus(ShiftTransferRequest.TransferStatus.PENDING);
        shiftTransferRepository.save(request);
        response.put("success", true);
        response.put("message", "Shift transfer request submitted successfully");
        response.put("requestId", request.getId());
        return response;
    }

    public List<ShiftTransferRequest> getRequestsByEmployee(String employeeId) {
        return shiftTransferRepository
                .findByRequesterIdOrTargetEmployeeIdOrderByCreatedAtDesc(employeeId, employeeId);
    }

    public List<ShiftTransferRequest> getPendingRequests() {
        return shiftTransferRepository.findByStatusOrderByCreatedAtDesc(
                ShiftTransferRequest.TransferStatus.PENDING);
    }

    public List<ShiftTransferRequest> getAllRequests() {
        return shiftTransferRepository.findAllByOrderByCreatedAtDesc();
    }

    public Map<String, Object> approveRequest(Long requestId, String adminRemarks) {
        Map<String, Object> response = new HashMap<>();
        ShiftTransferRequest request = shiftTransferRepository.findById(requestId)
                .orElse(null);

        if (request == null) {
            response.put("success", false);
            response.put("message", "Request not found");
            return response;
        }

        request.setStatus(ShiftTransferRequest.TransferStatus.APPROVED);
        request.setAdminRemarks(adminRemarks);
        shiftTransferRepository.save(request);

        response.put("success", true);
        response.put("message", "Shift transfer request approved");
        return response;
    }

    public Map<String, Object> rejectRequest(Long requestId, String adminRemarks) {
        Map<String, Object> response = new HashMap<>();
        ShiftTransferRequest request = shiftTransferRepository.findById(requestId)
                .orElse(null);

        if (request == null) {
            response.put("success", false);
            response.put("message", "Request not found");
            return response;
        }

        request.setStatus(ShiftTransferRequest.TransferStatus.REJECTED);
        request.setAdminRemarks(adminRemarks);
        shiftTransferRepository.save(request);

        response.put("success", true);
        response.put("message", "Shift transfer request rejected");
        return response;
    }

    public Map<String, Object> cancelRequest(Long requestId, String requesterId) {
        Map<String, Object> response = new HashMap<>();
        ShiftTransferRequest request = shiftTransferRepository.findById(requestId)
                .orElse(null);

        if (request == null) {
            response.put("success", false);
            response.put("message", "Request not found");
            return response;
        }

        if (!request.getRequesterId().equals(requesterId)) {
            response.put("success", false);
            response.put("message", "Unauthorized to cancel this request");
            return response;
        }

        request.setStatus(ShiftTransferRequest.TransferStatus.CANCELLED);
        shiftTransferRepository.save(request);

        response.put("success", true);
        response.put("message", "Shift transfer request cancelled");
        return response;
    }
}
