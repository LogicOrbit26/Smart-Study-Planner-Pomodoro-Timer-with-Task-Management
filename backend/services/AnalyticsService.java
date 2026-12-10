package backend.services;

import backend.enumspack.SessionType;
import backend.enumspack.TaskStatus;
import backend.models.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnalyticsService {

    public int calculateTotalPomodoros(List<StudySessionLog> logs) {

        int count = 0;

        for (StudySessionLog log : logs) {

            if (log.getSessionType() == SessionType.FOCUS) {
                count++;
            }
        }

        return count;
    }

    public int calculateCompletedTasks(List<StudyTask> tasks) {

        int count = 0;

        for (StudyTask task : tasks) {

            if (task.getStatus() == TaskStatus.DONE) {
                count++;
            }
        }

        return count;
    }

    public int calculateDailyFocusTime(List<StudySessionLog> logs) {

        int totalMinutes = 0;

        LocalDate today = LocalDate.now();

        for (StudySessionLog log : logs) {

            if (log.getSessionType() == SessionType.FOCUS &&
                    log.getCompletedAt().toLocalDate().equals(today)) {

                totalMinutes += log.getDurationMinutes();
            }
        }

        return totalMinutes;
    }

    public int calculateWeeklyFocusTime(List<StudySessionLog> logs) {

        int totalMinutes = 0;

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);

        for (StudySessionLog log : logs) {

            LocalDate sessionDate = log.getCompletedAt().toLocalDate();

            if (log.getSessionType() == SessionType.FOCUS &&
                    !sessionDate.isBefore(weekStart)) {

                totalMinutes += log.getDurationMinutes();
            }
        }

        return totalMinutes;
    }

    public int calculateStudyStreak(List<StudySessionLog> logs) {

        Set<LocalDate> studyDates = new HashSet<>();

        for (StudySessionLog log : logs) {
            studyDates.add(
                    log.getCompletedAt().toLocalDate());
        }

        int streak = 0;

        LocalDate current = LocalDate.now();

        while (studyDates.contains(current)) {

            streak++;

            current = current.minusDays(1);
        }

        return streak;
    }

    public Map<String, Integer> calculateSubjectWiseTime(
            List<StudySessionLog> logs) {

        Map<String, Integer> subjectTime = new HashMap<>();

        for (StudySessionLog log : logs) {

            if (log.getSessionType() == SessionType.FOCUS) {

                String subject = log.getSubject();

                subjectTime.put(
                        subject,
                        subjectTime.getOrDefault(subject, 0)
                                + log.getDurationMinutes());
            }
        }

        return subjectTime;
    }

    public double calculateCompletionPercentage(
            List<StudyTask> tasks) {

        if (tasks.isEmpty()) {
            return 0;
        }

        int completed = calculateCompletedTasks(tasks);

        return ((double) completed
                / tasks.size()) * 100;
    }
}