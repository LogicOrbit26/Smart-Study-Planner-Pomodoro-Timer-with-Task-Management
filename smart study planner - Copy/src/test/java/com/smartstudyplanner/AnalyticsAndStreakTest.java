package com.smartstudyplanner;

import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.model.StudyTask.Priority;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.backend.service.StreakService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.backend.timer.SessionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsAndStreakTest {

    @TempDir
    Path tempDir;

    @Test
    void testAnalyticsDuplicatePreventionAndStreaks() {
        JsonStorageManager storage = new JsonStorageManager(tempDir);
        TaskService taskService = new TaskService(storage);
        SessionService sessionService = new SessionService(storage);
        StreakService streakService = new StreakService();
        AnalyticsService analyticsService = new AnalyticsService(taskService, sessionService, streakService);

        var t1 = taskService.addTask("Calculus", "Mathematics", "Integrals", Priority.HIGH,
                LocalDate.now().toString(), 2, TaskStatus.COMPLETED);
        taskService.addTask("Physics Lab", "Physics", "Optics", Priority.MEDIUM,
                LocalDate.now().toString(), 2, TaskStatus.PENDING);

        LocalDateTime todayStart = LocalDate.now().atTime(10, 0);
        // Record session & test duplicate prevention
        StudySessionLog s1 = sessionService.recordCompletedSession(
                t1.getId(), t1.getTitle(), t1.getSubject(), SessionType.FOCUS,
                todayStart, todayStart.plusMinutes(25), 25 * 60);
        assertNotNull(s1);

        StudySessionLog duplicate = sessionService.recordCompletedSession(
                t1.getId(), t1.getTitle(), t1.getSubject(), SessionType.FOCUS,
                todayStart, todayStart.plusMinutes(25), 25 * 60);
        assertNull(duplicate);

        // Second session same day -> still 1 streak day
        LocalDateTime todayStart2 = LocalDate.now().atTime(14, 0);
        sessionService.recordCompletedSession(
                t1.getId(), t1.getTitle(), t1.getSubject(), SessionType.FOCUS,
                todayStart2, todayStart2.plusMinutes(25), 25 * 60);

        // Yesterday + 2 days ago -> 3-day current streak
        LocalDateTime yesterday = LocalDate.now().minusDays(1).atTime(11, 0);
        sessionService.recordCompletedSession(
                null, "General Study", "General", SessionType.FOCUS,
                yesterday, yesterday.plusMinutes(25), 25 * 60);

        LocalDateTime twoDaysAgo = LocalDate.now().minusDays(2).atTime(11, 0);
        sessionService.recordCompletedSession(
                null, "General Study", "General", SessionType.FOCUS,
                twoDaysAgo, twoDaysAgo.plusMinutes(25), 25 * 60);

        // Older 4-day streak with a gap -> longest streak should be 4
        for (int d = 10; d <= 13; d++) {
            LocalDateTime oldDt = LocalDate.now().minusDays(d).atTime(9, 0);
            sessionService.recordCompletedSession(
                    null, "Archive", "History", SessionType.FOCUS,
                    oldDt, oldDt.plusMinutes(20), 20 * 60);
        }

        assertEquals(3, analyticsService.getCurrentStreak());
        assertEquals(4, analyticsService.getLongestStreak());
        assertEquals(8, analyticsService.getTotalCompletedPomodoros());
        assertEquals(50.0, analyticsService.getTaskCompletionPercentage(), 0.01);
        assertEquals(50 * 60, analyticsService.getDailyStudySeconds(LocalDate.now()));
        assertTrue(analyticsService.getSubjectWiseStudyMinutes().containsKey("Mathematics"));

        // Reopen & verify session history persistence
        SessionService reloadedSessions = new SessionService(new JsonStorageManager(tempDir));
        List<StudySessionLog> all = reloadedSessions.getAllSessions();
        assertEquals(8, all.size());
    }
}
