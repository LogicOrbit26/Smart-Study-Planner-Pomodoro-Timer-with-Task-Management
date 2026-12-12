package com.smartstudyplanner.util;

import java.time.LocalDate;

/**
 * Input validation helpers for tasks and user settings.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void validateTask(String title, String subject, String dueDateText, int estimatedPomodoros) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        if (title.trim().length() > 120) {
            throw new IllegalArgumentException("Task title must be 120 characters or fewer.");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty.");
        }
        if (subject.trim().length() > 60) {
            throw new IllegalArgumentException("Subject must be 60 characters or fewer.");
        }
        LocalDate parsed = DateTimeUtils.parseIsoDate(dueDateText);
        if (parsed.isBefore(LocalDate.of(2000, 1, 1)) || parsed.isAfter(LocalDate.of(2100, 12, 31))) {
            throw new IllegalArgumentException("Due date must be between 2000-01-01 and 2100-12-31.");
        }
        if (estimatedPomodoros <= 0 || estimatedPomodoros > 100) {
            throw new IllegalArgumentException("Estimated Pomodoro sessions must be between 1 and 100.");
        }
    }

    public static void validateSettings(int focusMinutes, int shortBreakMinutes, int longBreakMinutes,
                                        int sessionsBeforeLongBreak, int dailyGoalMinutes) {
        if (focusMinutes < 1 || focusMinutes > 180) {
            throw new IllegalArgumentException("Focus duration must be between 1 and 180 minutes.");
        }
        if (shortBreakMinutes < 1 || shortBreakMinutes > 60) {
            throw new IllegalArgumentException("Short break duration must be between 1 and 60 minutes.");
        }
        if (longBreakMinutes < 1 || longBreakMinutes > 90) {
            throw new IllegalArgumentException("Long break duration must be between 1 and 90 minutes.");
        }
        if (sessionsBeforeLongBreak < 1 || sessionsBeforeLongBreak > 12) {
            throw new IllegalArgumentException("Sessions before long break must be between 1 and 12.");
        }
        if (dailyGoalMinutes < 10 || dailyGoalMinutes > 1440) {
            throw new IllegalArgumentException("Daily study goal must be between 10 and 1440 minutes.");
        }
    }
}
