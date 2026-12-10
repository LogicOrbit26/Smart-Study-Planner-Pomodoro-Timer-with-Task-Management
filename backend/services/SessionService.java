package backend.services;

import backend.models.StudySessionLog;

import java.util.ArrayList;
import java.util.List;

public class SessionService {

    private final List<StudySessionLog> sessionLogs;

    public SessionService() {
        this.sessionLogs = new ArrayList<>();
    }

    public void addSessionLog(StudySessionLog log) {
        sessionLogs.add(log);
    }

    public List<StudySessionLog> getAllSessionLogs() {
        return sessionLogs;
    }

    public List<StudySessionLog> getLogsForTask(int taskId) {

        List<StudySessionLog> result = new ArrayList<>();

        for (StudySessionLog log : sessionLogs) {

            if (log.getTaskId() == taskId) {
                result.add(log);
            }
        }

        return result;
    }

    public StudySessionLog getSessionById(int id) {

        for (StudySessionLog log : sessionLogs) {

            if (log.getId() == id) {
                return log;
            }
        }

        return null;
    }

    public boolean deleteSessionLog(int id) {

        return sessionLogs.removeIf(
                log -> log.getId() == id);
    }

    public int getTotalSessions() {
        return sessionLogs.size();
    }
}