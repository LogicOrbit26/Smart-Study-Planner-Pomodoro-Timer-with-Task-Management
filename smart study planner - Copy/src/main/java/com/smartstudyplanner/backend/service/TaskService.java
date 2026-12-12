package com.smartstudyplanner.backend.service;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.Priority;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ValidationUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Manages CRUD operations, search, filtering, sorting, and persistence for study tasks.
 */
public class TaskService {

    private final JsonStorageManager storageManager;
    private final List<StudyTask> tasks;

    public TaskService(JsonStorageManager storageManager) {
        this.storageManager = storageManager;
        this.tasks = new ArrayList<>(storageManager.loadTasks());
    }

    public synchronized List<StudyTask> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public synchronized Optional<StudyTask> getTaskById(String taskId) {
        if (taskId == null) {
            return Optional.empty();
        }
        return tasks.stream().filter(t -> taskId.equals(t.getId())).findFirst();
    }

    public synchronized StudyTask addTask(String title, String subject, String description,
                                          Priority priority, String dueDateStr,
                                          int estimatedPomodoros, TaskStatus status) {
        ValidationUtils.validateTask(title, subject, dueDateStr, estimatedPomodoros);
        LocalDate dueDate = DateTimeUtils.parseIsoDate(dueDateStr);

        StudyTask task = new StudyTask(
                title.trim(),
                subject.trim(),
                description != null ? description.trim() : "",
                priority,
                dueDate,
                estimatedPomodoros,
                status
        );
        tasks.add(task);
        persistTasks();
        return task;
    }

    public synchronized StudyTask updateTask(String taskId, String title, String subject, String description,
                                             Priority priority, String dueDateStr,
                                             int estimatedPomodoros, TaskStatus status) {
        StudyTask existing = getTaskById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found."));
        ValidationUtils.validateTask(title, subject, dueDateStr, estimatedPomodoros);
        LocalDate dueDate = DateTimeUtils.parseIsoDate(dueDateStr);

        existing.setTitle(title.trim());
        existing.setSubject(subject.trim());
        existing.setDescription(description != null ? description.trim() : "");
        existing.setPriority(priority != null ? priority : Priority.MEDIUM);
        existing.setDueDate(dueDate);
        existing.setEstimatedPomodoros(estimatedPomodoros);
        existing.setStatus(status != null ? status : TaskStatus.PENDING);

        persistTasks();
        return existing;
    }

    public synchronized boolean deleteTask(String taskId) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(taskId));
        if (removed) {
            persistTasks();
        }
        return removed;
    }

    public synchronized void markTaskCompleted(String taskId) {
        StudyTask task = getTaskById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found."));
        task.setStatus(TaskStatus.COMPLETED);
        persistTasks();
    }

    public synchronized void incrementCompletedPomodoro(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            return;
        }
        getTaskById(taskId).ifPresent(task -> {
            task.incrementCompletedPomodoros();
            persistTasks();
        });
    }

    public synchronized List<String> getDistinctSubjects() {
        Set<String> subjects = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (StudyTask task : tasks) {
            if (task.getSubject() != null && !task.getSubject().isBlank()) {
                subjects.add(task.getSubject().trim());
            }
        }
        return new ArrayList<>(subjects);
    }

    public synchronized List<StudyTask> searchAndFilter(String searchQuery, String subjectFilter,
                                                        Priority priorityFilter, TaskStatus statusFilter,
                                                        boolean sortByDueDate) {
        String query = searchQuery == null ? "" : searchQuery.trim().toLowerCase(Locale.ROOT);
        List<StudyTask> result = new ArrayList<>();

        for (StudyTask task : tasks) {
            if (!query.isEmpty()) {
                String title = task.getTitle() != null ? task.getTitle().toLowerCase(Locale.ROOT) : "";
                String subject = task.getSubject() != null ? task.getSubject().toLowerCase(Locale.ROOT) : "";
                String desc = task.getDescription() != null ? task.getDescription().toLowerCase(Locale.ROOT) : "";
                if (!title.contains(query) && !subject.contains(query) && !desc.contains(query)) {
                    continue;
                }
            }
            if (subjectFilter != null && !"All Subjects".equalsIgnoreCase(subjectFilter) && !subjectFilter.isBlank()) {
                if (task.getSubject() == null || !task.getSubject().equalsIgnoreCase(subjectFilter)) {
                    continue;
                }
            }
            if (priorityFilter != null && task.getPriority() != priorityFilter) {
                continue;
            }
            if (statusFilter != null && task.getStatus() != statusFilter) {
                continue;
            }
            result.add(task);
        }

        if (sortByDueDate) {
            result.sort(Comparator.comparing(
                    StudyTask::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder())
            ));
        }
        return result;
    }

    public synchronized List<StudyTask> getTodaysTasks() {
        LocalDate today = LocalDate.now();
        List<StudyTask> todays = new ArrayList<>();
        for (StudyTask task : tasks) {
            if (today.equals(task.getDueDate())) {
                todays.add(task);
            }
        }
        todays.sort(Comparator.comparing(StudyTask::getStatus));
        return todays;
    }

    public synchronized int getTotalTaskCount() {
        return tasks.size();
    }

    public synchronized int getCompletedTaskCount() {
        return (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
    }

    public synchronized int getPendingTaskCount() {
        return (int) tasks.stream().filter(t -> t.getStatus() != TaskStatus.COMPLETED).count();
    }

    private void persistTasks() {
        try {
            storageManager.saveTasks(tasks);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save tasks to disk: " + e.getMessage(), e);
        }
    }
}
