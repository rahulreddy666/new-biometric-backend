package com.example.biometricbackend.attendance.repository;

import com.example.biometricbackend.attendance.entity.BreakRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BreakRecordRepository extends JpaRepository<BreakRecord, Long> {

    Optional<BreakRecord> findByEmployeeIdAndActiveTrue(String employeeId);

    List<BreakRecord> findByAttendanceRecordId(Long attendanceRecordId);

    List<BreakRecord> findByEmployeeIdOrderByBreakStartDesc(String employeeId);

    @Query("SELECT b FROM BreakRecord b WHERE b.employeeId = :employeeId AND b.breakStart >= :startOfDay AND b.active = false")
    List<BreakRecord> findCompletedBreaksByEmployeeToday(
            String employeeId,
            LocalDateTime startOfDay
    );

    // ADD THIS METHOD
    List<BreakRecord> findAllByEmployeeIdAndBreakStartAfter(
            String employeeId,
            LocalDateTime startOfDay
    );
}