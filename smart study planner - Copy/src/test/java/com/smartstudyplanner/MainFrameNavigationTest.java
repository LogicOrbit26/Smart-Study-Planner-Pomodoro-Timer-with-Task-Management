package com.smartstudyplanner;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.Priority;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.service.StreakService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.frontend.ui.MainFrame;
import com.smartstudyplanner.util.ThemeManager;
import com.smartstudyplanner.util.ThemeManager.ThemePreset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MainFrameNavigationTest {

    @TempDir
    Path tempDir;

    @Test
    void testAllSidebarViewsAndThemeSwitching() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        JsonStorageManager storage = new JsonStorageManager(tempDir);
        TaskService taskService = new TaskService(storage);
        SessionService sessionService = new SessionService(storage);
        StreakService streakService = new StreakService();
        AnalyticsService analyticsService = new AnalyticsService(taskService, sessionService, streakService);
        SettingsService settingsService = new SettingsService(storage);
        PomodoroEngine engine = new PomodoroEngine(settingsService.getSettings());

        StudyTask task = taskService.addTask("Review UI", "Software Eng", "Verify navigation",
                Priority.HIGH, LocalDate.now().toString(), 3, TaskStatus.PENDING);

        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame(
                    taskService, sessionService, analyticsService, settingsService, engine, List.of()
            );
            try {
                frame.navigateTo(MainFrame.VIEW_DASHBOARD);
                frame.navigateTo(MainFrame.VIEW_TASKS);
                frame.navigateTo(MainFrame.VIEW_POMODORO);
                frame.navigateTo(MainFrame.VIEW_ANALYTICS);
                frame.navigateTo(MainFrame.VIEW_HISTORY);
                frame.navigateTo(MainFrame.VIEW_SETTINGS);

                frame.focusOnTask(task);
                for (ThemePreset preset : ThemePreset.values()) {
                    ThemeManager.setActivePreset(preset);
                    assertEquals(preset, ThemeManager.getActivePreset());
                    assertEquals(preset.getPrimary(), ThemeManager.getPrimary());
                    assertEquals(preset.getSecondary(), ThemeManager.getSecondary());
                }
                ThemeManager.setActivePreset(ThemePreset.FOREST_SAGE);

                frame.refreshAllViews();
            } finally {
                engine.shutdown();
                ThemeManager.removeListener(frame);
                frame.dispose();
            }
        });
    }
}
