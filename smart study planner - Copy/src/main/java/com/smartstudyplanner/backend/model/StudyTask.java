package com.smartstudyplanner.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents an academic study task with priority, due date, and Pomodoro progress tracking.
 */
public class StudyTask {

    public enum Priority {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High");

        private final String displayName;

        Priority(String displayName) {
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

    public enum TaskStatus {
        PENDING("Pending"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed");

        private final String displayName;

        TaskStatus(String displayName) {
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

    private String id;
    private String title;
    private String subject;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private int estimatedPomodoros;
    private int completedPomodoros;
    private TaskStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StudyTask() {
        this.id = UUID.randomUUID().toString();
        this.priority = Priority.MEDIUM;
        this.status = TaskStatus.PENDING;
        this.estimatedPomodoros = 1;
        this.completedPomodoros = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public StudyTask(String title, String subject, String description, Priority priority,
                     LocalDate dueDate, int estimatedPomodoros, TaskStatus status) {
        this();
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.dueDate = dueDate;
        this.estimatedPomodoros = Math.max(1, estimatedPomodoros);
        this.status = status != null ? status : TaskStatus.PENDING;
    }

    /**
     * Calculates progress percentage using: (Completed Pomodoros / Estimated Pomodoros) * 100.
     * Capped at 100.0% for progress bar display.
     */
    public double getProgressPercentage() {
        if (estimatedPomodoros <= 0) {
            return 0.0;
        }
        double raw = (completedPomodoros * 100.0) / estimatedPomodoros;
        return Math.min(100.0, Math.max(0.0, raw));
    }

    public void incrementCompletedPomodoros() {
        this.completedPomodoros++;
        if (this.status == TaskStatus.PENDING) {
            this.status = TaskStatus.IN_PROGRESS;
        }
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
        this.updatedAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public Priority getPriority() {
        return priority != null ? priority : Priority.MEDIUM;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        this.updatedAt = LocalDateTime.now();
    }

    public int getEstimatedPomodoros() {
        return estimatedPomodoros;
    }

    public void setEstimatedPomodoros(int estimatedPomodoros) {
        this.estimatedPomodoros = estimatedPomodoros;
        this.updatedAt = LocalDateTime.now();
    }

    public int getCompletedPomodoros() {
        return completedPomodoros;
    }

    public void setCompletedPomodoros(int completedPomodoros) {
        this.completedPomodoros = Math.max(0, completedPomodoros);
        this.updatedAt = LocalDateTime.now();
    }

    public TaskStatus getStatus() {
        return status != null ? status : TaskStatus.PENDING;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StudyTask that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return title + (subject != null && !subject.isBlank() ? " (" + subject + ")" : "");
    }
}
