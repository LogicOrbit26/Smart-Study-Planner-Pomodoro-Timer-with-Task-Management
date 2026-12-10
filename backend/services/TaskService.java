package backend.services;

import backend.enumspack.TaskStatus;
import backend.models.StudyTask;

import java.util.ArrayList;
import java.util.List;

public class TaskService {

    private final List<StudyTask> taskList;

    public TaskService() {
        this.taskList = new ArrayList<>();
    }

    public void addTask(StudyTask task) {
        taskList.add(task);
    }

    public List<StudyTask> getAllTasks() {
        return taskList;
    }

    public StudyTask getTaskById(int id) {

        for (StudyTask task : taskList) {

            if (task.getId() == id) {
                return task;
            }
        }

        return null;
    }

    public void updateTask(StudyTask updatedTask) {

        for (int i = 0; i < taskList.size(); i++) {

            if (taskList.get(i).getId() == updatedTask.getId()) {

                taskList.set(i, updatedTask);
                return;
            }
        }
    }

    public boolean deleteTask(int id) {

        return taskList.removeIf(
                task -> task.getId() == id);
    }

    public boolean startTask(int id) {

        StudyTask task = getTaskById(id);

        if (task == null) {
            return false;
        }

        task.setStatus(TaskStatus.IN_PROGRESS);
        return true;
    }

    public boolean completeTask(int id) {

        StudyTask task = getTaskById(id);

        if (task == null) {
            return false;
        }

        task.setStatus(TaskStatus.DONE);
        return true;
    }

    public boolean incrementPomodoroCount(int taskId) {

        StudyTask task = getTaskById(taskId);

        if (task == null) {
            return false;
        }

        task.incrementCompletedPomodoros();

        if (task.getCompletedPomodoros() >= task.getEstimatedPomodoros()) {

            task.setStatus(TaskStatus.DONE);

        } else {

            task.setStatus(TaskStatus.IN_PROGRESS);
        }

        return true;
    }
}