package com.example.biometricbackend.attendance.repository;

import com.example.biometricbackend.attendance.entity.AttendanceRecord;
import com.example.biometricbackend.attendance.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    // ── Legacy single-record lookup (kept for compatibility) ──────────────────
    Optional<AttendanceRecord> findByEmployeeIdAndAttendanceDate(String employeeId, LocalDate date);

    // ✅ Returns ALL records for an employee on a given date (supports multi-shift)
    List<AttendanceRecord> findByEmployeeIdAndAttendanceDateOrderByCheckInTimeAsc(
            String employeeId, LocalDate date);

    // ✅ FIXED — proper @Query replaces broken JPA derived method name
    // Called by AttendanceServiceImpl.getAllAttendanceHistory() → AdminDashboard
    @Query("SELECT a FROM AttendanceRecord a ORDER BY a.attendanceDate DESC, a.checkInTime DESC")
    List<AttendanceRecord> findAllOrderByDateDesc();

    // ✅ NEW — returns the currently active (not yet checked-out) record for today
    // Used by BreakServiceImpl so breaks always attach to the correct shift record
    @Query("SELECT a FROM AttendanceRecord a WHERE a.employeeId = :employeeId " +
           "AND a.attendanceDate = :date AND a.checkOutTime IS NULL " +
           "ORDER BY a.checkInTime DESC")
    List<AttendanceRecord> findActiveByEmployeeIdAndDate(String employeeId, LocalDate date);

    List<AttendanceRecord> findByEmployeeIdOrderByAttendanceDateDesc(String employeeId);

    List<AttendanceRecord> findByAttendanceDateOrderByCheckInTimeAsc(LocalDate date);

    List<AttendanceRecord> findByEmployeeIdAndAttendanceDateBetween(
            String employeeId, LocalDate start, LocalDate end);

    List<AttendanceRecord> findByStatusAndCheckOutTimeIsNull(AttendanceStatus status);

    @Query("SELECT a FROM AttendanceRecord a WHERE a.attendanceDate = :date " +
           "AND a.checkOutTime IS NULL AND a.checkInTime IS NOT NULL")
    List<AttendanceRecord> findCheckedInWithoutCheckout(LocalDate date);

    long countByEmployeeIdAndAttendanceDateBetweenAndStatus(
            String employeeId, LocalDate start, LocalDate end, AttendanceStatus status);

    // ✅ NEW — fetch ALL records within a date range (used by Select Period feature)
    @Query("SELECT a FROM AttendanceRecord a WHERE a.attendanceDate BETWEEN :fromDate AND :toDate " +
           "ORDER BY a.attendanceDate DESC, a.checkInTime DESC")
    List<AttendanceRecord> findByDateRangeBetween(LocalDate fromDate, LocalDate toDate);
}