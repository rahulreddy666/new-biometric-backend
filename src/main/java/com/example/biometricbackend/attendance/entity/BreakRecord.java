package com.example.biometricbackend.attendance.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "break_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BreakRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attendance_record_id")
    private Long attendanceRecordId;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "break_start", nullable = false)
    private LocalDateTime breakStart;

    @Column(name = "break_end")
    private LocalDateTime breakEnd;

    @Column(name = "break_type")
    private String breakType;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "active")
    private boolean active = true;
}
