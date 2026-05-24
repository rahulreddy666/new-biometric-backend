package com.example.biometricbackend.attendance.shifttransfer;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "shift_transfer_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShiftTransferRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requester_id", nullable = false)
    private String requesterId;

    @Column(name = "target_employee_id", nullable = false)
    private String targetEmployeeId;

    @Column(name = "requester_shift_id")
    private String requesterShiftId;

    @Column(name = "requester_shift_name")
    private String requesterShiftName;

    @Column(name = "target_shift_id")
    private String targetShiftId;

    @Column(name = "target_shift_name")
    private String targetShiftName;

    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Column(name = "reason")
    private String reason;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private TransferStatus status = TransferStatus.PENDING;

    @Column(name = "admin_remarks")
    private String adminRemarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum TransferStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CANCELLED
    }
}
