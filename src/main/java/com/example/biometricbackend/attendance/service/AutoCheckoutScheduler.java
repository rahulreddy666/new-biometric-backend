package com.example.biometricbackend.attendance.service;

import com.example.biometricbackend.attendance.entity.AttendanceRecord;
import com.example.biometricbackend.attendance.entity.AttendanceStatus;
import com.example.biometricbackend.attendance.repository.AttendanceRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AutoCheckoutScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoCheckoutScheduler.class);

    @Autowired
    private AttendanceRecordRepository attendanceRepository;

    // Runs every hour
    @Scheduled(fixedRate = 3600000)
    public void autoCheckoutEmployees() {
        log.info("[AutoCheckout] Running shift check at {}", LocalDateTime.now());
        LocalDate today = LocalDate.now();

        List<AttendanceRecord> openRecords = attendanceRepository.findCheckedInWithoutCheckout(today);

        for (AttendanceRecord record : openRecords) {
            try {
                if (record.getShiftEnd() == null) continue;

                // Parse shift end time
                String[] parts = record.getShiftEnd().split(":");
                int shiftEndHour = Integer.parseInt(parts[0]);
                int shiftEndMin = Integer.parseInt(parts[1]);

                LocalDateTime shiftEndDateTime = today.atTime(shiftEndHour, shiftEndMin);

                // Auto-checkout if past shift end by more than 30 minutes
                if (LocalDateTime.now().isAfter(shiftEndDateTime.plusMinutes(30))) {
                    record.setCheckOutTime(shiftEndDateTime);
                    record.setAutoCheckout(true);
                    record.setStatus(AttendanceStatus.AUTO_CHECKOUT);
                    record.setRemarks("Auto-checkout by system");

                    long totalMinutes = ChronoUnit.MINUTES.between(record.getCheckInTime(), shiftEndDateTime);
                    int breakMins = record.getBreakDurationMinutes() != null ? record.getBreakDurationMinutes() : 0;
                    double workedHours = (totalMinutes - breakMins) / 60.0;
                    record.setTotalHours(Math.round(workedHours * 100.0) / 100.0);

                    attendanceRepository.save(record);
                    log.info("[AutoCheckout] Auto-checked out employee: {}", record.getEmployeeId());
                }
            } catch (Exception e) {
                log.error("[AutoCheckout] Error processing employee {}: {}", record.getEmployeeId(), e.getMessage());
            }
        }
    }
}
