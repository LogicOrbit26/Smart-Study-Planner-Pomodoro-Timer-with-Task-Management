package com.smartstudyplanner;

import com.smartstudyplanner.backend.model.UserSettings;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonStorageRecoveryTest {

    @TempDir
    Path tempDir;

    @Test
    void testMissingAndCorruptedJsonFilesRecoverGracefully() throws IOException {
        // Missing files -> created automatically
        JsonStorageManager storage = new JsonStorageManager(tempDir);
        assertTrue(storage.loadTasks().isEmpty());
        assertTrue(storage.loadSessions().isEmpty());
        assertEquals(25, storage.loadSettings().getFocusDurationMinutes());

        assertTrue(Files.exists(tempDir.resolve("tasks.json")));
        assertTrue(Files.exists(tempDir.resolve("sessions.json")));
        assertTrue(Files.exists(tempDir.resolve("settings.json")));

        // Corrupt tasks.json and settings.json
        Files.writeString(tempDir.resolve("tasks.json"), "{ not valid json !!!", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("settings.json"), "corrupted", StandardCharsets.UTF_8);

        JsonStorageManager recovered = new JsonStorageManager(tempDir);
        assertTrue(recovered.loadTasks().isEmpty());
        UserSettings settings = recovered.loadSettings();
        assertEquals(25, settings.getFocusDurationMinutes());
        assertEquals("FOREST_SAGE", settings.getThemePresetName());

        // Legacy or invalid preset names safely fall back
        settings.setThemePresetName("NON_EXISTENT_THEME");
        assertEquals("FOREST_SAGE", settings.getThemePresetName());
        settings.setThemePresetName(null);
        assertEquals("FOREST_SAGE", settings.getThemePresetName());

        List<String> warnings = recovered.consumeWarnings();
        assertEquals(2, warnings.size());

        // Validate settings rejection
        SettingsService settingsService = new SettingsService(recovered);
        UserSettings invalid = new UserSettings();
        invalid.setFocusDurationMinutes(0);
        assertThrows(IllegalArgumentException.class, () -> settingsService.updateSettings(invalid));
    }
}
