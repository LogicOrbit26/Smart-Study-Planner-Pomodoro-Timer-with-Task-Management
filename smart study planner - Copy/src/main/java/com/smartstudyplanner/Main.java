package com.smartstudyplanner;

import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.service.StreakService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.frontend.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.List;

/**
 * Application entry point for Smart Study Planner - Pomodoro Timer and Task Management System.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        SwingUtilities.invokeLater(() -> {
            try {
                JsonStorageManager storageManager = new JsonStorageManager();
                TaskService taskService = new TaskService(storageManager);
                SessionService sessionService = new SessionService(storageManager);
                StreakService streakService = new StreakService();
                AnalyticsService analyticsService = new AnalyticsService(taskService, sessionService, streakService);
                SettingsService settingsService = new SettingsService(storageManager);
                PomodoroEngine pomodoroEngine = new PomodoroEngine(settingsService.getSettings());

                List<String> warnings = storageManager.consumeWarnings();
                MainFrame frame = new MainFrame(
                        taskService,
                        sessionService,
                        analyticsService,
                        settingsService,
                        pomodoroEngine,
                        warnings
                );
                frame.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start Smart Study Planner: " + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
