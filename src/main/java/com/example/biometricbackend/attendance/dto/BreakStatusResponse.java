package com.example.biometricbackend.attendance.dto;

/**
 * Comprehensive break status response object containing detailed information
 * about all break types taken during the day, active breaks, and overtime tracking.
 */
public class BreakStatusResponse {

    private String employeeId;
    private String shiftType;
    private String loginTime;
    private String logoutTime;
    private boolean onBreak;
    private String activeBreak;
    private String activeBreakInTime;
    private int totalBreakMinutesToday;

    // ─────────────────────────────────────────────────────────────────────────
    // BREAK_1 Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean break1In;
    private String break1InTime;
    private boolean break1Out;
    private String break1OutTime;
    private Integer break1DurationSeconds;
    private boolean break1Overtime;

    // ─────────────────────────────────────────────────────────────────────────
    // BREAK_2 Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean break2In;
    private String break2InTime;
    private boolean break2Out;
    private String break2OutTime;
    private Integer break2DurationSeconds;
    private boolean break2Overtime;

    // ─────────────────────────────────────────────────────────────────────────
    // BREAK_3 Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean break3In;
    private String break3InTime;
    private boolean break3Out;
    private String break3OutTime;
    private Integer break3DurationSeconds;
    private boolean break3Overtime;

    // ─────────────────────────────────────────────────────────────────────────
    // LUNCH Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean lunchIn;
    private String lunchInTime;
    private boolean lunchOut;
    private String lunchOutTime;
    private Integer lunchDurationSeconds;
    private boolean lunchOvertime;

    // ─────────────────────────────────────────────────────────────────────────
    // DINNER Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean dinnerIn;
    private String dinnerInTime;
    private boolean dinnerOut;
    private String dinnerOutTime;
    private Integer dinnerDurationSeconds;
    private boolean dinnerOvertime;

    // ─────────────────────────────────────────────────────────────────────────
    // BREAKFAST Fields
    // ─────────────────────────────────────────────────────────────────────────
    private boolean breakfastIn;
    private String breakfastInTime;
    private boolean breakfastOut;
    private String breakfastOutTime;
    private Integer breakfastDurationSeconds;
    private boolean breakfastOvertime;

    // ─────────────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ─────────────────────────────────────────────────────────────────────────

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getShiftType() {
        return shiftType;
    }

    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
    }

    public String getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(String loginTime) {
        this.loginTime = loginTime;
    }

    public String getLogoutTime() {
        return logoutTime;
    }

    public void setLogoutTime(String logoutTime) {
        this.logoutTime = logoutTime;
    }

    public boolean isOnBreak() {
        return onBreak;
    }

    public void setOnBreak(boolean onBreak) {
        this.onBreak = onBreak;
    }

    public String getActiveBreak() {
        return activeBreak;
    }

    public void setActiveBreak(String activeBreak) {
        this.activeBreak = activeBreak;
    }

    public String getActiveBreakInTime() {
        return activeBreakInTime;
    }

    public void setActiveBreakInTime(String activeBreakInTime) {
        this.activeBreakInTime = activeBreakInTime;
    }

    public int getTotalBreakMinutesToday() {
        return totalBreakMinutesToday;
    }

    public void setTotalBreakMinutesToday(int totalBreakMinutesToday) {
        this.totalBreakMinutesToday = totalBreakMinutesToday;
    }

    // BREAK_1
    public boolean isBreak1In() {
        return break1In;
    }

    public void setBreak1In(boolean break1In) {
        this.break1In = break1In;
    }

    public String getBreak1InTime() {
        return break1InTime;
    }

    public void setBreak1InTime(String break1InTime) {
        this.break1InTime = break1InTime;
    }

    public boolean isBreak1Out() {
        return break1Out;
    }

    public void setBreak1Out(boolean break1Out) {
        this.break1Out = break1Out;
    }

    public String getBreak1OutTime() {
        return break1OutTime;
    }

    public void setBreak1OutTime(String break1OutTime) {
        this.break1OutTime = break1OutTime;
    }

    public Integer getBreak1DurationSeconds() {
        return break1DurationSeconds;
    }

    public void setBreak1DurationSeconds(Integer break1DurationSeconds) {
        this.break1DurationSeconds = break1DurationSeconds;
    }

    public boolean isBreak1Overtime() {
        return break1Overtime;
    }

    public void setBreak1Overtime(boolean break1Overtime) {
        this.break1Overtime = break1Overtime;
    }

    // BREAK_2
    public boolean isBreak2In() {
        return break2In;
    }

    public void setBreak2In(boolean break2In) {
        this.break2In = break2In;
    }

    public String getBreak2InTime() {
        return break2InTime;
    }

    public void setBreak2InTime(String break2InTime) {
        this.break2InTime = break2InTime;
    }

    public boolean isBreak2Out() {
        return break2Out;
    }

    public void setBreak2Out(boolean break2Out) {
        this.break2Out = break2Out;
    }

    public String getBreak2OutTime() {
        return break2OutTime;
    }

    public void setBreak2OutTime(String break2OutTime) {
        this.break2OutTime = break2OutTime;
    }

    public Integer getBreak2DurationSeconds() {
        return break2DurationSeconds;
    }

    public void setBreak2DurationSeconds(Integer break2DurationSeconds) {
        this.break2DurationSeconds = break2DurationSeconds;
    }

    public boolean isBreak2Overtime() {
        return break2Overtime;
    }

    public void setBreak2Overtime(boolean break2Overtime) {
        this.break2Overtime = break2Overtime;
    }

    // BREAK_3
    public boolean isBreak3In() {
        return break3In;
    }

    public void setBreak3In(boolean break3In) {
        this.break3In = break3In;
    }

    public String getBreak3InTime() {
        return break3InTime;
    }

    public void setBreak3InTime(String break3InTime) {
        this.break3InTime = break3InTime;
    }

    public boolean isBreak3Out() {
        return break3Out;
    }

    public void setBreak3Out(boolean break3Out) {
        this.break3Out = break3Out;
    }

    public String getBreak3OutTime() {
        return break3OutTime;
    }

    public void setBreak3OutTime(String break3OutTime) {
        this.break3OutTime = break3OutTime;
    }

    public Integer getBreak3DurationSeconds() {
        return break3DurationSeconds;
    }

    public void setBreak3DurationSeconds(Integer break3DurationSeconds) {
        this.break3DurationSeconds = break3DurationSeconds;
    }

    public boolean isBreak3Overtime() {
        return break3Overtime;
    }

    public void setBreak3Overtime(boolean break3Overtime) {
        this.break3Overtime = break3Overtime;
    }

    // LUNCH
    public boolean isLunchIn() {
        return lunchIn;
    }

    public void setLunchIn(boolean lunchIn) {
        this.lunchIn = lunchIn;
    }

    public String getLunchInTime() {
        return lunchInTime;
    }

    public void setLunchInTime(String lunchInTime) {
        this.lunchInTime = lunchInTime;
    }

    public boolean isLunchOut() {
        return lunchOut;
    }

    public void setLunchOut(boolean lunchOut) {
        this.lunchOut = lunchOut;
    }

    public String getLunchOutTime() {
        return lunchOutTime;
    }

    public void setLunchOutTime(String lunchOutTime) {
        this.lunchOutTime = lunchOutTime;
    }

    public Integer getLunchDurationSeconds() {
        return lunchDurationSeconds;
    }

    public void setLunchDurationSeconds(Integer lunchDurationSeconds) {
        this.lunchDurationSeconds = lunchDurationSeconds;
    }

    public boolean isLunchOvertime() {
        return lunchOvertime;
    }

    public void setLunchOvertime(boolean lunchOvertime) {
        this.lunchOvertime = lunchOvertime;
    }

    // DINNER
    public boolean isDinnerIn() {
        return dinnerIn;
    }

    public void setDinnerIn(boolean dinnerIn) {
        this.dinnerIn = dinnerIn;
    }

    public String getDinnerInTime() {
        return dinnerInTime;
    }

    public void setDinnerInTime(String dinnerInTime) {
        this.dinnerInTime = dinnerInTime;
    }

    public boolean isDinnerOut() {
        return dinnerOut;
    }

    public void setDinnerOut(boolean dinnerOut) {
        this.dinnerOut = dinnerOut;
    }

    public String getDinnerOutTime() {
        return dinnerOutTime;
    }

    public void setDinnerOutTime(String dinnerOutTime) {
        this.dinnerOutTime = dinnerOutTime;
    }

    public Integer getDinnerDurationSeconds() {
        return dinnerDurationSeconds;
    }

    public void setDinnerDurationSeconds(Integer dinnerDurationSeconds) {
        this.dinnerDurationSeconds = dinnerDurationSeconds;
    }

    public boolean isDinnerOvertime() {
        return dinnerOvertime;
    }

    public void setDinnerOvertime(boolean dinnerOvertime) {
        this.dinnerOvertime = dinnerOvertime;
    }

    // BREAKFAST
    public boolean isBreakfastIn() {
        return breakfastIn;
    }

    public void setBreakfastIn(boolean breakfastIn) {
        this.breakfastIn = breakfastIn;
    }

    public String getBreakfastInTime() {
        return breakfastInTime;
    }

    public void setBreakfastInTime(String breakfastInTime) {
        this.breakfastInTime = breakfastInTime;
    }

    public boolean isBreakfastOut() {
        return breakfastOut;
    }

    public void setBreakfastOut(boolean breakfastOut) {
        this.breakfastOut = breakfastOut;
    }

    public String getBreakfastOutTime() {
        return breakfastOutTime;
    }

    public void setBreakfastOutTime(String breakfastOutTime) {
        this.breakfastOutTime = breakfastOutTime;
    }

    public Integer getBreakfastDurationSeconds() {
        return breakfastDurationSeconds;
    }

    public void setBreakfastDurationSeconds(Integer breakfastDurationSeconds) {
        this.breakfastDurationSeconds = breakfastDurationSeconds;
    }

    public boolean isBreakfastOvertime() {
        return breakfastOvertime;
    }

    public void setBreakfastOvertime(boolean breakfastOvertime) {
        this.breakfastOvertime = breakfastOvertime;
    }
}