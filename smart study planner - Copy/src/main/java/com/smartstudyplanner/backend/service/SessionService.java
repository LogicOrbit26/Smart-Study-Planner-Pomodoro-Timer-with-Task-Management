package com.smartstudyplanner.backend.service;

import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.model.StudySessionLog.CompletionStatus;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.backend.timer.SessionType;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Manages study session history logging, duplicate prevention, filtering, and persistence.
 */
public class SessionService {

    private final JsonStorageManager storageManager;
    private final List<StudySessionLog> sessions;

    public SessionService(JsonStorageManager storageManager) {
        this.storageManager = storageManager;
        this.sessions = new ArrayList<>(storageManager.loadSessions());
    }

    public synchronized List<StudySessionLog> getAllSessions() {
        List<StudySessionLog> copy = new ArrayList<>(sessions);
        copy.sort(Comparator.comparing(
                StudySessionLog::getStartTime,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return copy;
    }

    public synchronized List<StudySessionLog> getCompletedFocusSessions() {
        List<StudySessionLog> result = new ArrayList<>();
        for (StudySessionLog log : sessions) {
            if (log.getSessionType() == SessionType.FOCUS
                    && log.getCompletionStatus() == CompletionStatus.COMPLETED) {
                result.add(log);
            }
        }
        return result;
    }

    /**
     * Records a completed study session permanently while preventing duplicate entries.
     */
    public synchronized StudySessionLog recordCompletedSession(String taskId, String taskName, String subject,
                                                                SessionType sessionType, LocalDateTime startTime,
                                                                LocalDateTime endTime, long durationSeconds) {
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Session duration must be greater than zero.");
        }
        StudySessionLog candidate = new StudySessionLog(
                taskId,
                taskName,
                subject,
                sessionType,
                startTime,
                endTime,
                durationSeconds,
                CompletionStatus.COMPLETED
        );

        if (isDuplicate(candidate)) {
            return null;
        }

        sessions.add(candidate);
        persistSessions();
        return candidate;
    }

    private boolean isDuplicate(StudySessionLog candidate) {
        for (StudySessionLog existing : sessions) {
            if (Objects.equals(existing.getSessionId(), candidate.getSessionId())) {
                return true;
            }
            if (existing.getSessionType() == candidate.getSessionType()
                    && Objects.equals(existing.getTaskId(), candidate.getTaskId())
                    && existing.getStartTime() != null
                    && candidate.getStartTime() != null
                    && Math.abs(java.time.Duration.between(existing.getStartTime(), candidate.getStartTime()).getSeconds()) <= 1) {
                return true;
            }
        }
        return false;
    }

    public synchronized List<StudySessionLog> filterSessions(String taskSearch, String subjectFilter, LocalDate dateFilter) {
        String query = taskSearch == null ? "" : taskSearch.trim().toLowerCase(Locale.ROOT);
        List<StudySessionLog> filtered = new ArrayList<>();

        for (StudySessionLog log : getAllSessions()) {
            if (!query.isEmpty()) {
                String taskName = log.getTaskName() != null ? log.getTaskName().toLowerCase(Locale.ROOT) : "";
                String subject = log.getSubject() != null ? log.getSubject().toLowerCase(Locale.ROOT) : "";
                if (!taskName.contains(query) && !subject.contains(query)) {
                    continue;
                }
            }
            if (subjectFilter != null && !"All Subjects".equalsIgnoreCase(subjectFilter) && !subjectFilter.isBlank()) {
                if (log.getSubject() == null || !log.getSubject().equalsIgnoreCase(subjectFilter)) {
                    continue;
                }
            }
            if (dateFilter != null) {
                if (log.getStartTime() == null || !log.getStartTime().toLocalDate().equals(dateFilter)) {
                    continue;
                }
            }
            filtered.add(log);
        }
        return filtered;
    }

    public synchronized List<String> getDistinctSubjects() {
        Set<String> subjects = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (StudySessionLog log : sessions) {
            if (log.getSubject() != null && !log.getSubject().isBlank()) {
                subjects.add(log.getSubject().trim());
            }
        }
        return new ArrayList<>(subjects);
    }

    public synchronized long getTotalCompletedFocusSeconds() {
        long total = 0;
        for (StudySessionLog log : getCompletedFocusSessions()) {
            total += log.getDurationSeconds();
        }
        return total;
    }

    private void persistSessions() {
        try {
            storageManager.saveSessions(sessions);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save study sessions to disk: " + e.getMessage(), e);
        }
    }
}
