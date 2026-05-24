package com.example.biometricbackend.attendance.shifttransfer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShiftTransferRepository extends JpaRepository<ShiftTransferRequest, Long> {

    List<ShiftTransferRequest> findByRequesterIdOrderByCreatedAtDesc(String requesterId);

    List<ShiftTransferRequest> findByTargetEmployeeIdOrderByCreatedAtDesc(String targetEmployeeId);

    List<ShiftTransferRequest> findByStatusOrderByCreatedAtDesc(ShiftTransferRequest.TransferStatus status);

    List<ShiftTransferRequest> findAllByOrderByCreatedAtDesc();

    List<ShiftTransferRequest> findByRequesterIdOrTargetEmployeeIdOrderByCreatedAtDesc(
            String requesterId, String targetEmployeeId);
}
