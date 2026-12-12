package com.smartstudyplanner.backend.service;

import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.model.StudyTask;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dynamically computes study analytics, productivity charts data, and task completion metrics.
 */
public class AnalyticsService {

    private final TaskService taskService;
    private final SessionService sessionService;
    private final StreakService streakService;

    public AnalyticsService(TaskService taskService, SessionService sessionService, StreakService streakService) {
        this.taskService = taskService;
        this.sessionService = sessionService;
        this.streakService = streakService;
    }

    public long getTotalStudySeconds() {
        return sessionService.getTotalCompletedFocusSeconds();
    }

    public double getTotalStudyHours() {
        return getTotalStudySeconds() / 3600.0;
    }

    public long getDailyStudySeconds(LocalDate date) {
        long total = 0;
        for (StudySessionLog log : sessionService.getCompletedFocusSessions()) {
            if (log.getStartTime() != null && log.getStartTime().toLocalDate().equals(date)) {
                total += log.getDurationSeconds();
            }
        }
        return total;
    }

    public double getDailyStudyMinutes(LocalDate date) {
        return getDailyStudySeconds(date) / 60.0;
    }

    public long getWeeklyStudySeconds() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);
        long total = 0;
        for (StudySessionLog log : sessionService.getCompletedFocusSessions()) {
            if (log.getStartTime() != null) {
                LocalDate d = log.getStartTime().toLocalDate();
                if (!d.isBefore(weekStart) && !d.isAfter(today)) {
                    total += log.getDurationSeconds();
                }
            }
        }
        return total;
    }

    public long getMonthlyStudySeconds() {
        YearMonth currentMonth = YearMonth.now();
        long total = 0;
        for (StudySessionLog log : sessionService.getCompletedFocusSessions()) {
            if (log.getStartTime() != null && YearMonth.from(log.getStartTime()).equals(currentMonth)) {
                total += log.getDurationSeconds();
            }
        }
        return total;
    }

    public int getTotalCompletedPomodoros() {
        return sessionService.getCompletedFocusSessions().size();
    }

    public double getTaskCompletionPercentage() {
        List<StudyTask> all = taskService.getAllTasks();
        if (all.isEmpty()) {
            return 0.0;
        }
        long completed = taskService.getCompletedTaskCount();
        return (completed * 100.0) / all.size();
    }

    public Map<String, Double> getSubjectWiseStudyMinutes() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (StudySessionLog log : sessionService.getCompletedFocusSessions()) {
            String subject = (log.getSubject() == null || log.getSubject().isBlank()) ? "General" : log.getSubject().trim();
            map.merge(subject, log.getDurationSeconds() / 60.0, Double::sum);
        }
        return map;
    }

    public Map<LocalDate, Double> getLastNDaysStudyMinutes(int days) {
        Map<LocalDate, Double> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            result.put(date, getDailyStudyMinutes(date));
        }
        return result;
    }

    public String getMostProductiveDaySummary() {
        List<StudySessionLog> completed = sessionService.getCompletedFocusSessions();
        if (completed.isEmpty()) {
            return "No sessions yet";
        }
        Map<LocalDate, Long> byDate = new LinkedHashMap<>();
        for (StudySessionLog log : completed) {
            if (log.getStartTime() != null) {
                LocalDate d = log.getStartTime().toLocalDate();
                byDate.merge(d, log.getDurationSeconds(), Long::sum);
            }
        }
        LocalDate bestDate = null;
        long maxSec = -1;
        for (Map.Entry<LocalDate, Long> entry : byDate.entrySet()) {
            if (entry.getValue() > maxSec) {
                maxSec = entry.getValue();
                bestDate = entry.getKey();
            }
        }
        if (bestDate == null) {
            return "No sessions yet";
        }
        return bestDate + " (" + Math.round(maxSec / 60.0) + "m)";
    }

    public int getCurrentStreak() {
        return streakService.calculateCurrentStreak(sessionService.getCompletedFocusSessions());
    }

    public int getLongestStreak() {
        return streakService.calculateLongestStreak(sessionService.getCompletedFocusSessions());
    }
}
