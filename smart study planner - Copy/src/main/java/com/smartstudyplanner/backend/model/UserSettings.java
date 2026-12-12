package com.smartstudyplanner.backend.model;

import com.smartstudyplanner.util.ThemeManager.ThemePreset;

/**
 * Persistent user configuration for Pomodoro durations, goals, notifications, and UI theme preset.
 */
public class UserSettings {

    public static final String DEFAULT_THEME_PRESET = "FOREST_SAGE";

    private int focusDurationMinutes;
    private int shortBreakDurationMinutes;
    private int longBreakDurationMinutes;
    private int sessionsBeforeLongBreak;
    private int dailyStudyGoalMinutes;
    private boolean soundNotificationsEnabled;
    private String themePresetName;

    public UserSettings() {
        resetDefaults();
    }

    public static UserSettings defaults() {
        return new UserSettings();
    }

    public void resetDefaults() {
        this.focusDurationMinutes = 25;
        this.shortBreakDurationMinutes = 5;
        this.longBreakDurationMinutes = 15;
        this.sessionsBeforeLongBreak = 4;
        this.dailyStudyGoalMinutes = 120;
        this.soundNotificationsEnabled = true;
        this.themePresetName = DEFAULT_THEME_PRESET;
    }

    public int getFocusDurationMinutes() {
        return focusDurationMinutes;
    }

    public void setFocusDurationMinutes(int focusDurationMinutes) {
        this.focusDurationMinutes = focusDurationMinutes;
    }

    public int getShortBreakDurationMinutes() {
        return shortBreakDurationMinutes;
    }

    public void setShortBreakDurationMinutes(int shortBreakDurationMinutes) {
        this.shortBreakDurationMinutes = shortBreakDurationMinutes;
    }

    public int getLongBreakDurationMinutes() {
        return longBreakDurationMinutes;
    }

    public void setLongBreakDurationMinutes(int longBreakDurationMinutes) {
        this.longBreakDurationMinutes = longBreakDurationMinutes;
    }

    public int getSessionsBeforeLongBreak() {
        return sessionsBeforeLongBreak;
    }

    public void setSessionsBeforeLongBreak(int sessionsBeforeLongBreak) {
        this.sessionsBeforeLongBreak = sessionsBeforeLongBreak;
    }

    public int getDailyStudyGoalMinutes() {
        return dailyStudyGoalMinutes;
    }

    public void setDailyStudyGoalMinutes(int dailyStudyGoalMinutes) {
        this.dailyStudyGoalMinutes = dailyStudyGoalMinutes;
    }

    public boolean isSoundNotificationsEnabled() {
        return soundNotificationsEnabled;
    }

    public void setSoundNotificationsEnabled(boolean soundNotificationsEnabled) {
        this.soundNotificationsEnabled = soundNotificationsEnabled;
    }

    public String getThemePresetName() {
        return ThemePreset.fromName(themePresetName).name();
    }

    public void setThemePresetName(String themePresetName) {
        this.themePresetName = ThemePreset.fromName(themePresetName).name();
    }

    public ThemePreset getThemePreset() {
        return ThemePreset.fromName(themePresetName);
    }

    public void setThemePreset(ThemePreset preset) {
        this.themePresetName = (preset != null ? preset : ThemePreset.FOREST_SAGE).name();
    }
}
