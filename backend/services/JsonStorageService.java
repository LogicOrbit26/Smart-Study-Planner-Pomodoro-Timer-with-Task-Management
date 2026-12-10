package backend.services;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import backend.models.*;

import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonStorageService {

    private static final String TASK_FILE = "tasks.json";
    private static final String SESSION_FILE = "sessions.json";

    private final Gson gson;

    public JsonStorageService() {

        gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public void saveTasks(List<StudyTask> tasks) {

        try (FileWriter writer = new FileWriter(TASK_FILE)) {

            gson.toJson(tasks, writer);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public List<StudyTask> loadTasks() {

        try (FileReader reader = new FileReader(TASK_FILE)) {

            Type type = new TypeToken<ArrayList<StudyTask>>() {
            }.getType();

            List<StudyTask> tasks = gson.fromJson(reader, type);

            return tasks != null
                    ? tasks
                    : new ArrayList<>();

        } catch (Exception e) {

            return new ArrayList<>();
        }
    }

    public void saveSessions(
            List<StudySessionLog> sessions) {

        try (FileWriter writer = new FileWriter(SESSION_FILE)) {

            gson.toJson(sessions, writer);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public List<StudySessionLog> loadSessions() {

        try (FileReader reader = new FileReader(SESSION_FILE)) {

            Type type = new TypeToken<ArrayList<StudySessionLog>>() {
            }.getType();

            List<StudySessionLog> sessions = gson.fromJson(reader, type);

            return sessions != null
                    ? sessions
                    : new ArrayList<>();

        } catch (Exception e) {

            return new ArrayList<>();
        }
    }
}