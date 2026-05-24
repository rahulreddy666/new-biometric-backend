package com.example.biometricbackend.attendance.config;

import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class ShiftConfig {

    public static final Map<String, Map<String, String>> SHIFTS = new HashMap<>();

    static {
        Map<String, String> morningShift = new HashMap<>();
        morningShift.put("name", "Morning Shift");
        morningShift.put("start", "06:00");
        morningShift.put("end", "14:00");
        SHIFTS.put("SHIFT_MORNING", morningShift);

        Map<String, String> generalShift = new HashMap<>();
        generalShift.put("name", "General Shift");
        generalShift.put("start", "09:00");
        generalShift.put("end", "18:00");
        SHIFTS.put("SHIFT_GENERAL", generalShift);

        Map<String, String> eveningShift = new HashMap<>();
        eveningShift.put("name", "Evening Shift");
        eveningShift.put("start", "14:00");
        eveningShift.put("end", "22:00");
        SHIFTS.put("SHIFT_EVENING", eveningShift);

        Map<String, String> nightShift = new HashMap<>();
        nightShift.put("name", "Night Shift");
        nightShift.put("start", "22:00");
        nightShift.put("end", "06:00");
        SHIFTS.put("SHIFT_NIGHT", nightShift);
    }
}
