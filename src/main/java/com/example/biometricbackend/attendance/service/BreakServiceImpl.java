package com.example.biometricbackend.attendance.service;

import com.example.biometricbackend.attendance.dto.BreakRequest;
import com.example.biometricbackend.attendance.dto.BreakStatusResponse;
import com.example.biometricbackend.attendance.entity.AttendanceRecord;
import com.example.biometricbackend.attendance.entity.AttendanceStatus;
import com.example.biometricbackend.attendance.entity.BreakRecord;
import com.example.biometricbackend.attendance.repository.AttendanceRecordRepository;
import com.example.biometricbackend.attendance.repository.BreakRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class BreakServiceImpl implements BreakService {

    @Autowired
    private BreakRecordRepository breakRecordRepository;

    @Autowired
    private AttendanceRecordRepository attendanceRepository;

    // ── Per-shift break durations (seconds) ──────────────────────────────────
    private static final Map<String, Integer> DEFAULT_ALLOWED_SECONDS = new HashMap<>();
    static {
        DEFAULT_ALLOWED_SECONDS.put("BREAK_1",    10 * 60);
        DEFAULT_ALLOWED_SECONDS.put("BREAK_2",     5 * 60);
        DEFAULT_ALLOWED_SECONDS.put("BREAK_3",     2 * 60);
        DEFAULT_ALLOWED_SECONDS.put("LUNCH",      45 * 60);
        DEFAULT_ALLOWED_SECONDS.put("DINNER",     45 * 60);
        DEFAULT_ALLOWED_SECONDS.put("BREAKFAST",  20 * 60);
    }

    // ── Shift-aware break order ───────────────────────────────────────────────
    // ✅ FIXED: defines the correct required order for each shift
    // Backend enforces this order — a break cannot start until all previous
    // breaks in the order are completed (breakEnd is not null, isActive is false)
    private static final Map<String, List<String>> SHIFT_BREAK_ORDER = new HashMap<>();
    static {
        // General Shift: Break1 → Lunch → Break2 → Break3
        SHIFT_BREAK_ORDER.put("GENERAL",
            Arrays.asList("BREAK_1", "LUNCH", "BREAK_2", "BREAK_3"));

        // A Shift: Break1 → Breakfast → Break2 → Lunch → Break3
        SHIFT_BREAK_ORDER.put("SHIFT_A",
            Arrays.asList("BREAK_1", "BREAKFAST", "BREAK_2", "LUNCH", "BREAK_3"));

        // B Shift: Break1 → Break2 → Dinner → Break3
        SHIFT_BREAK_ORDER.put("SHIFT_B",
            Arrays.asList("BREAK_1", "BREAK_2", "DINNER", "BREAK_3"));
    }

    // ── Human-readable break label for error messages ─────────────────────────
    private static final Map<String, String> BREAK_LABELS = new HashMap<>();
    static {
        BREAK_LABELS.put("BREAK_1",   "Break 1");
        BREAK_LABELS.put("BREAK_2",   "Break 2");
        BREAK_LABELS.put("BREAK_3",   "Break 3");
        BREAK_LABELS.put("LUNCH",     "Lunch Break");
        BREAK_LABELS.put("DINNER",    "Dinner Break");
        BREAK_LABELS.put("BREAKFAST", "Breakfast");
    }

    private int getAllowedSeconds(String breakType, String shiftType) {
        if ("LUNCH".equals(breakType) && "SHIFT_A".equals(shiftType)) return 25 * 60;
        return DEFAULT_ALLOWED_SECONDS.getOrDefault(breakType, 10 * 60);
    }

    // ── Get active attendance record for today ────────────────────────────────
    private AttendanceRecord getActiveAttendance(String empId) {
        List<AttendanceRecord> activeRecords = attendanceRepository
                .findActiveByEmployeeIdAndDate(empId, LocalDate.now());
        return activeRecords.isEmpty() ? null : activeRecords.get(0);
    }

    // ── Get attendance record for a specific date (latest) ────────────────────
    private AttendanceRecord getAttendanceForDate(String empId, LocalDate date) {
        List<AttendanceRecord> records = attendanceRepository
                .findByEmployeeIdAndAttendanceDateOrderByCheckInTimeAsc(empId, date);
        if (records.isEmpty()) return null;
        return records.get(records.size() - 1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // START BREAK
    // ✅ FIXED: Added shift-aware break order validation
    // A break cannot start until all previous breaks in the shift order
    // are fully completed (breakEnd not null AND isActive = false)
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public Map<String, Object> startBreak(BreakRequest request) {
        Map<String, Object> response = new HashMap<>();
        String empId = request.getEmployeeId();

        // ── Handle stale active break from a previous day ─────────────────────
        Optional<BreakRecord> existingOpt = breakRecordRepository
                .findByEmployeeIdAndActiveTrue(empId);

        if (existingOpt.isPresent()) {
            BreakRecord stale = existingOpt.get();
            boolean isFromToday = stale.getBreakStart() != null &&
                    stale.getBreakStart().toLocalDate().equals(LocalDate.now());

            if (isFromToday) {
                response.put("success", false);
                response.put("message", "Already on break: " +
                        BREAK_LABELS.getOrDefault(stale.getBreakType(), stale.getBreakType()));
                return response;
            }

            // Auto-close stale break from previous day
            stale.setBreakEnd(stale.getBreakStart().plusSeconds(
                    DEFAULT_ALLOWED_SECONDS.getOrDefault(stale.getBreakType(), 0)));
            stale.setActive(false);
            long staleDur = ChronoUnit.SECONDS.between(stale.getBreakStart(), stale.getBreakEnd());
            stale.setDurationMinutes((int) (staleDur / 60));
            breakRecordRepository.save(stale);
        }

        // ── Validate active attendance record ─────────────────────────────────
        AttendanceRecord attendance = getActiveAttendance(empId);

        if (attendance == null) {
            response.put("success", false);
            response.put("message",
                "No active attendance record found. Please mark attendance first.");
            return response;
        }

        String breakType = request.getBreakType() != null
                ? request.getBreakType().toUpperCase().trim()
                : "BREAK_1";

        // ── Read shift type from attendance record ────────────────────────────
        // ✅ No need to pass shiftType in request — it's stored on attendance
        String shiftType = attendance.getShiftType() != null
                ? attendance.getShiftType().toUpperCase().trim()
                : "GENERAL";

        // ── Fetch today's completed break records for this attendance ─────────
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<BreakRecord> todayBreaks = breakRecordRepository
                .findCompletedBreaksByEmployeeToday(empId, startOfDay);

        // Filter to only breaks belonging to this attendance record
        List<BreakRecord> attendanceBreaks = new ArrayList<>();
        for (BreakRecord b : todayBreaks) {
            if (Objects.equals(b.getAttendanceRecordId(), attendance.getId())) {
                attendanceBreaks.add(b);
            }
        }

        // ── Check if this break type is already completed ─────────────────────
        boolean alreadyDone = attendanceBreaks.stream()
                .anyMatch(b -> breakType.equalsIgnoreCase(b.getBreakType())
                        && !b.isActive()
                        && b.getBreakEnd() != null);

        if (alreadyDone) {
            response.put("success", false);
            response.put("message", BREAK_LABELS.getOrDefault(breakType, breakType)
                    + " has already been completed for this shift today.");
            return response;
        }

        // ── ✅ SHIFT-AWARE BREAK ORDER VALIDATION ─────────────────────────────
        // Get the correct break order for this shift
        List<String> breakOrder = SHIFT_BREAK_ORDER.getOrDefault(shiftType,
                SHIFT_BREAK_ORDER.get("GENERAL"));

        int requestedIndex = breakOrder.indexOf(breakType);

        if (requestedIndex > 0) {
            // Check every break that comes BEFORE the requested break in the order
            for (int i = 0; i < requestedIndex; i++) {
                String previousBreak = breakOrder.get(i);

                // Check if this previous break is completed in today's records
                boolean previousDone = attendanceBreaks.stream()
                        .anyMatch(b -> previousBreak.equalsIgnoreCase(b.getBreakType())
                                && !b.isActive()
                                && b.getBreakEnd() != null);

                if (!previousDone) {
                    // ✅ Block: previous break not yet done
                    String previousLabel  = BREAK_LABELS.getOrDefault(previousBreak, previousBreak);
                    String requestedLabel = BREAK_LABELS.getOrDefault(breakType, breakType);
                    response.put("success", false);
                    response.put("message",
                        "Please complete " + previousLabel +
                        " before starting " + requestedLabel +
                        ". Required order for " + shiftType + ": " +
                        String.join(" → ", breakOrder.stream()
                            .map(b -> BREAK_LABELS.getOrDefault(b, b))
                            .toArray(String[]::new)));
                    return response;
                }
            }
        }
        // ── End of order validation ───────────────────────────────────────────

        // ── Create and save the new break record ──────────────────────────────
        BreakRecord breakRecord = new BreakRecord();
        breakRecord.setEmployeeId(empId);
        breakRecord.setBreakStart(LocalDateTime.now());
        breakRecord.setBreakType(breakType);
        breakRecord.setAttendanceRecordId(attendance.getId());
        breakRecord.setActive(true);
        breakRecordRepository.save(breakRecord);

        attendance.setStatus(AttendanceStatus.ON_BREAK);
        attendanceRepository.save(attendance);

        response.put("success",   true);
        response.put("message",   BREAK_LABELS.getOrDefault(breakType, breakType) + " started");
        response.put("breakId",   breakRecord.getId());
        response.put("breakType", breakType);
        response.put("shiftType", shiftType);
        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // END BREAK
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public Map<String, Object> endBreak(String employeeId) {
        Map<String, Object> response = new HashMap<>();

        BreakRecord activeBreak = breakRecordRepository
                .findByEmployeeIdAndActiveTrue(employeeId)
                .orElse(null);

        if (activeBreak == null) {
            response.put("success", false);
            response.put("message", "No active break found");
            return response;
        }

        LocalDateTime now = LocalDateTime.now();
        activeBreak.setBreakEnd(now);
        activeBreak.setActive(false);

        long durationSeconds = ChronoUnit.SECONDS.between(activeBreak.getBreakStart(), now);
        int  durationMinutes = (int) (durationSeconds / 60);
        activeBreak.setDurationMinutes(durationMinutes);
        breakRecordRepository.save(activeBreak);

        AttendanceRecord attendance = getActiveAttendance(employeeId);
        if (attendance != null) {
            int current = attendance.getBreakDurationMinutes() != null
                    ? attendance.getBreakDurationMinutes() : 0;
            attendance.setBreakDurationMinutes(current + durationMinutes);
            attendance.setStatus(AttendanceStatus.PRESENT);
            attendanceRepository.save(attendance);
        }

        response.put("success",         true);
        response.put("message",
                BREAK_LABELS.getOrDefault(activeBreak.getBreakType(),
                        activeBreak.getBreakType()) + " ended");
        response.put("durationMinutes", durationMinutes);
        response.put("durationSeconds", durationSeconds);
        response.put("breakType",       activeBreak.getBreakType());
        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET BREAK STATUS — TODAY
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public BreakStatusResponse getBreakStatus(String employeeId) {
        return getBreakStatusByDate(employeeId, LocalDate.now());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET BREAK STATUS FOR A SPECIFIC DATE
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public BreakStatusResponse getBreakStatusByDate(String employeeId, LocalDate date) {
        BreakStatusResponse res = new BreakStatusResponse();
        res.setEmployeeId(employeeId);

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay   = date.atTime(23, 59, 59);

        // ── Find the attendance record for the given date ─────────────────────
        AttendanceRecord attendance = null;

        if (date.equals(LocalDate.now())) {
            attendance = getActiveAttendance(employeeId);
            if (attendance == null) {
                List<AttendanceRecord> allToday = attendanceRepository
                        .findByEmployeeIdAndAttendanceDateOrderByCheckInTimeAsc(employeeId, date);
                if (!allToday.isEmpty()) attendance = allToday.get(allToday.size() - 1);
            }
        } else {
            attendance = getAttendanceForDate(employeeId, date);
        }

        final AttendanceRecord finalAttendance = attendance;

        if (finalAttendance != null) {
            String shiftKey = finalAttendance.getShiftType() != null
                    ? finalAttendance.getShiftType() : "GENERAL";
            res.setShiftType(shiftKey);
            if (finalAttendance.getCheckInTime()  != null)
                res.setLoginTime(finalAttendance.getCheckInTime().toString());
            if (finalAttendance.getCheckOutTime() != null)
                res.setLogoutTime(finalAttendance.getCheckOutTime().toString());
        } else {
            res.setShiftType("GENERAL");
        }

        // ── Fetch all break records for this employee on this date ────────────
        List<BreakRecord> allBreaks = breakRecordRepository
                .findAllByEmployeeIdAndBreakStartAfter(employeeId, startOfDay)
                .stream()
                .filter(b -> b.getBreakStart() != null &&
                             !b.getBreakStart().isAfter(endOfDay))
                .collect(java.util.stream.Collectors.toList());

        // ── Filter to attendance record if available ───────────────────────────
        if (finalAttendance != null && finalAttendance.getId() != null) {
            List<BreakRecord> filtered = allBreaks.stream()
                    .filter(b -> Objects.equals(b.getAttendanceRecordId(),
                            finalAttendance.getId()))
                    .collect(java.util.stream.Collectors.toList());
            if (!filtered.isEmpty()) allBreaks = filtered;
        }

        // ── Active break detection ────────────────────────────────────────────
        BreakRecord activeRecord = allBreaks.stream()
                .filter(BreakRecord::isActive)
                .findFirst()
                .orElse(null);

        if (activeRecord != null) {
            res.setOnBreak(true);
            res.setActiveBreak(activeRecord.getBreakType());
            res.setActiveBreakInTime(activeRecord.getBreakStart().toString());
        } else {
            res.setOnBreak(false);
        }

        String shiftType = res.getShiftType();

        // ── Map each break record to the response fields ──────────────────────
        for (BreakRecord b : allBreaks) {
            String  bt      = b.getBreakType() != null
                    ? b.getBreakType().toUpperCase() : "";
            boolean isDone  = !b.isActive() && b.getBreakEnd() != null;
            String  inTime  = b.getBreakStart() != null
                    ? b.getBreakStart().toString() : null;
            String  outTime = b.getBreakEnd()   != null
                    ? b.getBreakEnd().toString()   : null;

            Integer durSec = null;
            if (isDone && b.getBreakStart() != null && b.getBreakEnd() != null) {
                durSec = (int) ChronoUnit.SECONDS.between(
                        b.getBreakStart(), b.getBreakEnd());
            }

            boolean overtime = false;
            if (durSec != null) {
                overtime = durSec > getAllowedSeconds(bt, shiftType);
            }

            switch (bt) {
                case "BREAK_1":
                    res.setBreak1In(true); res.setBreak1InTime(inTime);
                    if (isDone) {
                        res.setBreak1Out(true); res.setBreak1OutTime(outTime);
                        res.setBreak1DurationSeconds(durSec);
                        res.setBreak1Overtime(overtime);
                    }
                    break;
                case "BREAK_2":
                    res.setBreak2In(true); res.setBreak2InTime(inTime);
                    if (isDone) {
                        res.setBreak2Out(true); res.setBreak2OutTime(outTime);
                        res.setBreak2DurationSeconds(durSec);
                        res.setBreak2Overtime(overtime);
                    }
                    break;
                case "BREAK_3":
                    res.setBreak3In(true); res.setBreak3InTime(inTime);
                    if (isDone) {
                        res.setBreak3Out(true); res.setBreak3OutTime(outTime);
                        res.setBreak3DurationSeconds(durSec);
                        res.setBreak3Overtime(overtime);
                    }
                    break;
                case "LUNCH":
                    res.setLunchIn(true); res.setLunchInTime(inTime);
                    if (isDone) {
                        res.setLunchOut(true); res.setLunchOutTime(outTime);
                        res.setLunchDurationSeconds(durSec);
                        res.setLunchOvertime(overtime);
                    }
                    break;
                case "DINNER":
                    res.setDinnerIn(true); res.setDinnerInTime(inTime);
                    if (isDone) {
                        res.setDinnerOut(true); res.setDinnerOutTime(outTime);
                        res.setDinnerDurationSeconds(durSec);
                        res.setDinnerOvertime(overtime);
                    }
                    break;
                case "BREAKFAST":
                    res.setBreakfastIn(true); res.setBreakfastInTime(inTime);
                    if (isDone) {
                        res.setBreakfastOut(true); res.setBreakfastOutTime(outTime);
                        res.setBreakfastDurationSeconds(durSec);
                        res.setBreakfastOvertime(overtime);
                    }
                    break;
                default:
                    break;
            }
        }

        int totalMin = allBreaks.stream()
                .filter(b -> !b.isActive() && b.getDurationMinutes() != null)
                .mapToInt(BreakRecord::getDurationMinutes)
                .sum();
        res.setTotalBreakMinutesToday(totalMin);

        return res;
    }
}