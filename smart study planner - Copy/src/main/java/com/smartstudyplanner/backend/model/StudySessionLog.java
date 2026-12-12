package com.smartstudyplanner.backend.model;

import com.smartstudyplanner.backend.timer.SessionType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a completed or recorded Pomodoro study session.
 */
public class StudySessionLog {

    public enum CompletionStatus {
        COMPLETED("Completed"),
        SKIPPED("Skipped"),
        INTERRUPTED("Interrupted");

        private final String displayName;

        CompletionStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private String sessionId;
    private String taskId;
    private String taskName;
    private String subject;
    private SessionType sessionType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationSeconds;
    private CompletionStatus completionStatus;

    public StudySessionLog() {
        this.sessionId = UUID.randomUUID().toString();
        this.completionStatus = CompletionStatus.COMPLETED;
    }

    public StudySessionLog(String taskId, String taskName, String subject, SessionType sessionType,
                           LocalDateTime startTime, LocalDateTime endTime, long durationSeconds,
                           CompletionStatus completionStatus) {
        this();
        this.taskId = taskId;
        this.taskName = taskName != null && !taskName.isBlank() ? taskName : "General Study";
        this.subject = subject != null && !subject.isBlank() ? subject : "General";
        this.sessionType = sessionType != null ? sessionType : SessionType.FOCUS;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationSeconds = Math.max(0, durationSeconds);
        this.completionStatus = completionStatus != null ? completionStatus : CompletionStatus.COMPLETED;
    }

    public double getDurationMinutes() {
        return durationSeconds / 60.0;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public SessionType getSessionType() {
        return sessionType != null ? sessionType : SessionType.FOCUS;
    }

    public void setSessionType(SessionType sessionType) {
        this.sessionType = sessionType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(long durationSeconds) {
        this.durationSeconds = Math.max(0, durationSeconds);
    }

    public CompletionStatus getCompletionStatus() {
        return completionStatus != null ? completionStatus : CompletionStatus.COMPLETED;
    }

    public void setCompletionStatus(CompletionStatus completionStatus) {
        this.completionStatus = completionStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StudySessionLog that)) return false;
        return Objects.equals(sessionId, that.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId);
    }
}
