package backend.models;

import backend.enumspack.Priority;
import backend.enumspack.TaskStatus;

public class StudyTask {

    private int id;
    private String title;
    private String subject;
    private Priority priority;
    private int estimatedPomodoros;
    private int completedPomodoros;
    private TaskStatus status;

    public StudyTask(int id,
            String title,
            String subject,
            Priority priority,
            int estimatedPomodoros,
            int completedPomodoros,
            TaskStatus status) {

        this.id = id;
        this.title = title;
        this.subject = subject;
        this.priority = priority;
        this.estimatedPomodoros = estimatedPomodoros;
        this.completedPomodoros = completedPomodoros;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public Priority getPriority() {
        return priority;
    }

    public int getEstimatedPomodoros() {
        return estimatedPomodoros;
    }

    public int getCompletedPomodoros() {
        return completedPomodoros;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setEstimatedPomodoros(int estimatedPomodoros) {
        this.estimatedPomodoros = estimatedPomodoros;
    }

    public void setCompletedPomodoros(int completedPomodoros) {
        this.completedPomodoros = completedPomodoros;
    }

    public void incrementCompletedPomodoros() {
        this.completedPomodoros++;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public double getCompletionPercentage() {

        if (estimatedPomodoros == 0) {
            return 0;
        }

        return ((double) completedPomodoros / estimatedPomodoros) * 100;
    }

    @Override
    public String toString() {
        return "StudyTask{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", subject='" + subject + '\'' +
                ", priority=" + priority +
                ", estimatedPomodoros=" + estimatedPomodoros +
                ", completedPomodoros=" + completedPomodoros +
                ", status=" + status +
                '}';
    }
}