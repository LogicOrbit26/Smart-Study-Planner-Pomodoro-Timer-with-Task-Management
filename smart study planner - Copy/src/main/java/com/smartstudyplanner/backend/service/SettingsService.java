package com.smartstudyplanner.backend.service;

import com.smartstudyplanner.backend.model.UserSettings;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.util.ValidationUtils;

import java.io.IOException;

/**
 * Manages loading, validating, updating, and restoring user application settings.
 */
public class SettingsService {

    private final JsonStorageManager storageManager;
    private UserSettings currentSettings;

    public SettingsService(JsonStorageManager storageManager) {
        this.storageManager = storageManager;
        this.currentSettings = storageManager.loadSettings();
    }

    public synchronized UserSettings getSettings() {
        return currentSettings;
    }

    public synchronized void updateSettings(UserSettings updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Settings cannot be null.");
        }
        ValidationUtils.validateSettings(
                updated.getFocusDurationMinutes(),
                updated.getShortBreakDurationMinutes(),
                updated.getLongBreakDurationMinutes(),
                updated.getSessionsBeforeLongBreak(),
                updated.getDailyStudyGoalMinutes()
        );
        this.currentSettings = updated;
        persist();
    }

    public synchronized UserSettings restoreDefaults() {
        this.currentSettings = UserSettings.defaults();
        persist();
        return this.currentSettings;
    }

    private void persist() {
        try {
            storageManager.saveSettings(currentSettings);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save settings to disk: " + e.getMessage(), e);
        }
    }
}
