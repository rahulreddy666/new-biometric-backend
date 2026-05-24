package com.example.biometricbackend.attendance.service;

import com.example.biometricbackend.attendance.dto.AttendanceMarkRequest;
import com.example.biometricbackend.attendance.dto.CheckoutRequest;
import com.example.biometricbackend.attendance.entity.AttendanceRecord;
import com.example.biometricbackend.attendance.entity.AttendanceStatus;
import com.example.biometricbackend.attendance.repository.AttendanceRecordRepository;
import com.example.biometricbackend.attendance.repository.BreakRecordRepository;
import com.example.biometricbackend.biometric.entity.Employee;
import com.example.biometricbackend.biometric.entity.Guest;
import com.example.biometricbackend.biometric.repository.EmployeeRepository;
import com.example.biometricbackend.biometric.repository.GuestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceRecordRepository attendanceRepository;

    @Autowired
    private BreakRecordRepository breakRecordRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // ✅ For resolving guest names in getAllAttendanceHistory()
    @Autowired
    private GuestRepository guestRepository;

    @Override
    public Map<String, Object> markAttendance(AttendanceMarkRequest request) {
        Map<String, Object> response = new HashMap<>();
        LocalDate today = LocalDate.now();

        List<AttendanceRecord> todayRecords = attendanceRepository
                .findByEmployeeIdAndAttendanceDateOrderByCheckInTimeAsc(
                        request.getEmployeeId(), today);

        String incomingShiftType = request.getShiftType();

        for (AttendanceRecord existing : todayRecords) {
            String existingShift = existing.getShiftType();
            boolean sameShift = Objects.equals(existingShift, incomingShiftType);

            if (sameShift) {
                if (existing.getCheckOutTime() != null) {
                    response.put("success", false);
                    response.put("message", "Attendance already completed for today for shift: "
                            + incomingShiftType);
                    response.put("record", existing);
                    return response;
                } else {
                    response.put("success", false);
                    response.put("message", "Already checked in for shift: "
                            + incomingShiftType + ". Please mark out first.");
                    response.put("record", existing);
                    return response;
                }
            } else {
                if (existing.getCheckOutTime() == null) {
                    response.put("success", false);
                    response.put("message", "You are currently checked in for shift: "
                            + existingShift + ". Please mark out before switching shifts.");
                    response.put("record", existing);
                    return response;
                }
            }
        }

        // ✅ Look up employee role
        String employeeRole = "EMPLOYEE";
        try {
            Optional<Employee> empOpt = employeeRepository.findByEmployeeId(
                    request.getEmployeeId());
            if (empOpt.isPresent() && empOpt.get().getRole() != null) {
                employeeRole = empOpt.get().getRole().toUpperCase().trim();
            }
        } catch (Exception e) {
            // default to EMPLOYEE if lookup fails
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setEmployeeId(request.getEmployeeId());
        record.setAttendanceDate(today);
        record.setCheckInTime(LocalDateTime.now());
        record.setShiftType(incomingShiftType);
        record.setShiftId(request.getShiftId());
        record.setShiftName(request.getShiftName());
        record.setShiftStart(request.getShiftStart());
        record.setShiftEnd(request.getShiftEnd());
        record.setDeviceName(request.getDeviceName());
        record.setBreakDurationMinutes(0);
        record.setEmployeeRole(employeeRole);

        if (request.getShiftStart() != null) {
            try {
                LocalTime shiftStart    = LocalTime.parse(request.getShiftStart());
                LocalTime lateThreshold = shiftStart.plusMinutes(15);
                record.setStatus(LocalTime.now().isAfter(lateThreshold)
                        ? AttendanceStatus.LATE
                        : AttendanceStatus.PRESENT);
            } catch (Exception e) {
                record.setStatus(AttendanceStatus.PRESENT);
            }
        } else {
            record.setStatus(AttendanceStatus.PRESENT);
        }

        attendanceRepository.save(record);
        response.put("success", true);
        response.put("message", "Attendance marked successfully");
        response.put("record",  record);
        return response;
    }

    @Override
    public Map<String, Object> checkOut(CheckoutRequest request) {
        Map<String, Object> response = new HashMap<>();
        LocalDate today = LocalDate.now();

        List<AttendanceRecord> activeRecords = attendanceRepository
                .findActiveByEmployeeIdAndDate(request.getEmployeeId(), today);

        AttendanceRecord record = activeRecords.isEmpty() ? null : activeRecords.get(0);

        if (record == null) {
            response.put("success", false);
            response.put("message", "No active check-in found for today");
            return response;
        }

        LocalDateTime now = LocalDateTime.now();
        record.setCheckOutTime(now);
        record.setRemarks(request.getRemarks());

        long   totalMinutes = ChronoUnit.MINUTES.between(record.getCheckInTime(), now);
        int    breakMinutes = record.getBreakDurationMinutes() != null
                                ? record.getBreakDurationMinutes() : 0;
        double workedHours  = (totalMinutes - breakMinutes) / 60.0;
        record.setTotalHours(Math.round(workedHours * 100.0) / 100.0);
        record.setStatus(AttendanceStatus.CHECKED_OUT);

        attendanceRepository.save(record);
        response.put("success",    true);
        response.put("message",    "Checked out successfully");
        response.put("totalHours", record.getTotalHours());
        response.put("record",     record);
        return response;
    }

    @Override
    public List<AttendanceRecord> getAttendanceHistory(String employeeId) {
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
    }

    @Override
    public Map<String, Object> getTodayAttendance(String employeeId) {
        Map<String, Object> response = new HashMap<>();
        LocalDate today = LocalDate.now();

        List<AttendanceRecord> activeRecords = attendanceRepository
                .findActiveByEmployeeIdAndDate(employeeId, today);

        AttendanceRecord record = null;
        if (!activeRecords.isEmpty()) {
            record = activeRecords.get(0);
        } else {
            List<AttendanceRecord> allToday = attendanceRepository
                    .findByEmployeeIdAndAttendanceDateOrderByCheckInTimeAsc(employeeId, today);
            if (!allToday.isEmpty()) {
                record = allToday.get(allToday.size() - 1);
            }
        }

        response.put("found",  record != null);
        response.put("record", record);
        return response;
    }

    @Override
    public List<AttendanceRecord> getAllTodayAttendance() {
        return attendanceRepository.findByAttendanceDateOrderByCheckInTimeAsc(LocalDate.now());
    }

    @Override
    public List<AttendanceRecord> getAllAttendanceHistory() {
        List<AttendanceRecord> records = attendanceRepository.findAllOrderByDateDesc();
        return resolveEmployeeNames(records);
    }

    // ✅ NEW — fetch all records in a date range with name resolution
    @Override
    public List<AttendanceRecord> getAttendanceByDateRange(String fromDate, String toDate) {
        LocalDate from = LocalDate.parse(fromDate);
        LocalDate to   = LocalDate.parse(toDate);
        List<AttendanceRecord> records = attendanceRepository.findByDateRangeBetween(from, to);
        return resolveEmployeeNames(records);
    }

    // ✅ Extracted helper — resolves Employee/Guest names for any list of records
    private List<AttendanceRecord> resolveEmployeeNames(List<AttendanceRecord> records) {
        for (AttendanceRecord record : records) {
            String empId        = record.getEmployeeId();
            String resolvedName = null;

            // Step 1: Try Employee table (EMPLOYEE, INTERN, ADMIN)
            try {
                Optional<Employee> empOpt = employeeRepository.findByEmployeeId(empId);
                if (empOpt.isPresent()) {
                    resolvedName = empOpt.get().getName();
                }
            } catch (Exception ignored) {}

            // Step 2: Try Guest table if not found in Employee table
            if (resolvedName == null) {
                try {
                    Optional<Guest> guestOpt = guestRepository.findByGuestId(empId);
                    if (guestOpt.isPresent()) {
                        resolvedName = guestOpt.get().getName();
                    }
                } catch (Exception ignored) {}
            }

            // Step 3: Fallback
            record.setEmployeeName(resolvedName != null ? resolvedName : "—");
        }
        return records;
    }

    @Override
    public Map<String, Object> getAttendanceSummary(
            String employeeId, String month, String year) {

        Map<String, Object> response = new HashMap<>();

        int        m     = Integer.parseInt(month);
        int        y     = Integer.parseInt(year);
        LocalDate  start = LocalDate.of(y, m, 1);
        LocalDate  end   = start.withDayOfMonth(start.lengthOfMonth());

        List<AttendanceRecord> records = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, start, end);

        long presentDays = records.stream()
                .filter(r -> r.getStatus() == AttendanceStatus.PRESENT
                          || r.getStatus() == AttendanceStatus.LATE
                          || r.getStatus() == AttendanceStatus.CHECKED_OUT)
                .count();

        double totalHours = records.stream()
                .filter(r -> r.getTotalHours() != null)
                .mapToDouble(AttendanceRecord::getTotalHours)
                .sum();

        response.put("employeeId",  employeeId);
        response.put("month",       month);
        response.put("year",        year);
        response.put("totalDays",   records.size());
        response.put("presentDays", presentDays);
        response.put("totalHours",  Math.round(totalHours * 100.0) / 100.0);
        response.put("records",     records);
        return response;
    }
}