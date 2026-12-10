package backend.models;

import backend.enumspack.SessionType;

import java.time.LocalDateTime;

public class StudySessionLog {

    private int id;
    private int taskId;
    private String subject;
    private int durationMinutes;
    private LocalDateTime completedAt;
    private SessionType sessionType;

    public StudySessionLog(int id,
            int taskId,
            String subject,
            int durationMinutes,
            LocalDateTime completedAt,
            SessionType sessionType) {

        this.id = id;
        this.taskId = taskId;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.completedAt = completedAt;
        this.sessionType = sessionType;
    }

    public int getId() {
        return id;
    }

    public int getTaskId() {
        return taskId;
    }

    public String getSubject() {
        return subject;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    @Override
    public String toString() {
        return "StudySessionLog{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", subject='" + subject + '\'' +
                ", durationMinutes=" + durationMinutes +
                ", completedAt=" + completedAt +
                ", sessionType=" + sessionType +
                '}';
    }
}