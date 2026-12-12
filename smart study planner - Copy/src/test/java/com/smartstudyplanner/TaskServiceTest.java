package com.smartstudyplanner;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.Priority;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.storage.JsonStorageManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void testCrudSearchFilterSortAndPersistence() {
        JsonStorageManager storage = new JsonStorageManager(tempDir);
        TaskService service = new TaskService(storage);

        // 1. Create
        StudyTask t1 = service.addTask("DSA Trees", "Algorithms", "Binary trees & AVL",
                Priority.HIGH, "2026-12-20", 4, TaskStatus.PENDING);
        StudyTask t2 = service.addTask("OS Scheduling", "Operating Systems", "CPU scheduling",
                Priority.MEDIUM, "2026-12-15", 2, TaskStatus.IN_PROGRESS);

        assertEquals(2, service.getTotalTaskCount());
        assertEquals(0.0, t1.getProgressPercentage());

        // 2. Edit
        service.updateTask(t1.getId(), "DSA Trees & Graphs", "Algorithms", "Updated desc",
                Priority.HIGH, "2026-12-18", 4, TaskStatus.IN_PROGRESS);
        assertEquals("DSA Trees & Graphs", service.getTaskById(t1.getId()).orElseThrow().getTitle());

        // 11. Progress update
        service.incrementCompletedPomodoro(t1.getId());
        service.incrementCompletedPomodoro(t1.getId());
        assertEquals(50.0, service.getTaskById(t1.getId()).orElseThrow().getProgressPercentage(), 0.01);

        // 4. Search, filter, sort by due date
        List<StudyTask> sorted = service.searchAndFilter("", "All Subjects", null, null, true);
        assertEquals(2, sorted.size());
        assertEquals("OS Scheduling", sorted.get(0).getTitle()); // 2026-12-15 before 2026-12-18

        List<StudyTask> filteredHigh = service.searchAndFilter("Trees", "Algorithms", Priority.HIGH, TaskStatus.IN_PROGRESS, true);
        assertEquals(1, filteredHigh.size());

        // 14 & 15. Reopen persistence
        TaskService reloaded = new TaskService(new JsonStorageManager(tempDir));
        assertEquals(2, reloaded.getTotalTaskCount());
        assertEquals(50.0, reloaded.getTaskById(t1.getId()).orElseThrow().getProgressPercentage(), 0.01);

        // 3. Delete
        assertTrue(reloaded.deleteTask(t2.getId()));
        assertEquals(1, reloaded.getTotalTaskCount());
    }

    @Test
    void testInvalidTaskInputsAreRejected() {
        TaskService service = new TaskService(new JsonStorageManager(tempDir));

        assertThrows(IllegalArgumentException.class, () ->
                service.addTask("", "Math", "desc", Priority.LOW, "2026-12-20", 2, TaskStatus.PENDING));

        assertThrows(IllegalArgumentException.class, () ->
                service.addTask("Valid Title", "Math", "desc", Priority.LOW, "2026-12-20", 0, TaskStatus.PENDING));

        assertThrows(IllegalArgumentException.class, () ->
                service.addTask("Valid Title", "Math", "desc", Priority.LOW, "2026-02-30", 2, TaskStatus.PENDING));
    }
}
