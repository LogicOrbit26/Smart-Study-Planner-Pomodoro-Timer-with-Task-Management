package com.smartstudyplanner.backend.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.UserSettings;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Handles UTF-8 JSON persistence for tasks, study sessions, and user settings using Gson.
 * Safely handles missing directories/files, corrupted JSON recovery, and atomic writes.
 */
public class JsonStorageManager {

    private static final String TASKS_FILE = "tasks.json";
    private static final String SESSIONS_FILE = "sessions.json";
    private static final String SETTINGS_FILE = "settings.json";

    private final Path dataDirectory;
    private final Gson gson;
    private final List<String> startupWarnings = new ArrayList<>();

    public JsonStorageManager() {
        this(Paths.get("data"));
    }

    public JsonStorageManager(Path dataDirectory) {
        this.dataDirectory = Objects.requireNonNull(dataDirectory, "Data directory must not be null");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        ensureDataDirectoryExists();
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public synchronized List<String> consumeWarnings() {
        List<String> copy = new ArrayList<>(startupWarnings);
        startupWarnings.clear();
        return copy;
    }

    public synchronized List<StudyTask> loadTasks() {
        Path file = dataDirectory.resolve(TASKS_FILE);
        Type listType = new TypeToken<List<StudyTask>>() {}.getType();
        List<StudyTask> loaded = readJsonFile(file, listType, new ArrayList<>());
        if (loaded == null) {
            loaded = new ArrayList<>();
        }
        // Filter out any null entries from manually edited JSON
        loaded.removeIf(Objects::isNull);
        return loaded;
    }

    public synchronized void saveTasks(List<StudyTask> tasks) throws IOException {
        Path file = dataDirectory.resolve(TASKS_FILE);
        writeJsonFile(file, tasks != null ? tasks : List.of());
    }

    public synchronized List<StudySessionLog> loadSessions() {
        Path file = dataDirectory.resolve(SESSIONS_FILE);
        Type listType = new TypeToken<List<StudySessionLog>>() {}.getType();
        List<StudySessionLog> loaded = readJsonFile(file, listType, new ArrayList<>());
        if (loaded == null) {
            loaded = new ArrayList<>();
        }
        loaded.removeIf(Objects::isNull);
        return loaded;
    }

    public synchronized void saveSessions(List<StudySessionLog> sessions) throws IOException {
        Path file = dataDirectory.resolve(SESSIONS_FILE);
        writeJsonFile(file, sessions != null ? sessions : List.of());
    }

    public synchronized UserSettings loadSettings() {
        Path file = dataDirectory.resolve(SETTINGS_FILE);
        UserSettings loaded = readJsonFile(file, UserSettings.class, UserSettings.defaults());
        return loaded != null ? loaded : UserSettings.defaults();
    }

    public synchronized void saveSettings(UserSettings settings) throws IOException {
        Path file = dataDirectory.resolve(SETTINGS_FILE);
        writeJsonFile(file, settings != null ? settings : UserSettings.defaults());
    }

    private void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            startupWarnings.add("Could not create data directory at " + dataDirectory + ": " + e.getMessage());
        }
    }

    private <T> T readJsonFile(Path file, Type typeOfT, T defaultValue) {
        ensureDataDirectoryExists();
        if (!Files.exists(file)) {
            try {
                writeJsonFile(file, defaultValue);
            } catch (IOException e) {
                startupWarnings.add("Could not create default file " + file.getFileName() + ": " + e.getMessage());
            }
            return defaultValue;
        }

        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            if (content == null || content.isBlank()) {
                backupCorruptedFile(file, "File was empty");
                writeJsonFile(file, defaultValue);
                return defaultValue;
            }
            T parsed = gson.fromJson(content, typeOfT);
            if (parsed == null) {
                backupCorruptedFile(file, "Parsed JSON was null");
                writeJsonFile(file, defaultValue);
                return defaultValue;
            }
            return parsed;
        } catch (JsonParseException e) {
            backupCorruptedFile(file, e.getMessage());
            try {
                writeJsonFile(file, defaultValue);
            } catch (IOException writeEx) {
                startupWarnings.add("Failed to reset corrupted " + file.getFileName() + ": " + writeEx.getMessage());
            }
            return defaultValue;
        } catch (IOException e) {
            startupWarnings.add("Failed to read " + file.getFileName() + ": " + e.getMessage());
            return defaultValue;
        }
    }

    private void backupCorruptedFile(Path file, String reason) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path backup = file.resolveSibling(file.getFileName() + ".corrupt." + timestamp + ".bak");
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            startupWarnings.add(file.getFileName() + " was corrupted (" + reason + "). Backed up to " + backup.getFileName() + " and restored defaults.");
        } catch (IOException ex) {
            startupWarnings.add(file.getFileName() + " was corrupted (" + reason + ") and backup failed: " + ex.getMessage());
        }
    }

    private void writeJsonFile(Path targetFile, Object data) throws IOException {
        Files.createDirectories(dataDirectory);
        Path tempFile = targetFile.resolveSibling(targetFile.getFileName() + ".tmp");
        String json = gson.toJson(data);
        Files.writeString(tempFile, json, StandardCharsets.UTF_8);
        try {
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            try {
                return LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (Exception e) {
                throw new JsonParseException("Invalid LocalDate: " + json, e);
            }
        }
    }

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            try {
                return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (Exception e) {
                throw new JsonParseException("Invalid LocalDateTime: " + json, e);
            }
        }
    }
}
