package com.capstone.scheduler;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Central engine of the scheduler: owns the in-memory task list,
 * applies scheduling/priority rules, and delegates persistence to FileStorage.
 */
public class TaskManager {

    private final List<Task> tasks;
    private final FileStorage storage;
    private int nextId;

    public TaskManager(FileStorage storage) {
        this.storage = storage;
        this.tasks = new ArrayList<>(storage.loadTasks());
        this.nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    public Task addTask(String title, String description, LocalDateTime dueDateTime, Priority priority) {
        Task task = new Task(nextId++, title, description, dueDateTime, priority, Status.PENDING);
        tasks.add(task);
        persist();
        return task;
    }

    public boolean removeTask(int id) {
        boolean removed = tasks.removeIf(t -> t.getId() == id);
        if (removed) persist();
        return removed;
    }

    public Optional<Task> findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst();
    }

    public boolean markComplete(int id) {
        Optional<Task> found = findById(id);
        found.ifPresent(t -> t.setStatus(Status.COMPLETED));
        found.ifPresent(t -> persist());
        return found.isPresent();
    }

    public boolean updateStatus(int id, Status status) {
        Optional<Task> found = findById(id);
        found.ifPresent(t -> t.setStatus(status));
        found.ifPresent(t -> persist());
        return found.isPresent();
    }

    /**
     * Returns all tasks sorted first by priority (HIGH first), then by
     * the closest due date — this is the core "smart scheduling" ordering.
     */
    public List<Task> getTasksSortedBySchedule() {
        List<Task> copy = new ArrayList<>(tasks);
        copy.sort(Comparator
                .comparingInt((Task t) -> t.getPriority().getWeight())
                .thenComparing(Task::getDueDateTime));
        return copy;
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksByStatus(Status status) {
        return tasks.stream().filter(t -> t.getStatus() == status).toList();
    }

    /**
     * Tasks due within the given number of minutes from now, not yet completed.
     * Used by ReminderService to decide what to alert on.
     */
    public List<Task> getUpcomingTasks(long withinMinutes) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime window = now.plusMinutes(withinMinutes);
        List<Task> upcoming = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getStatus() != Status.COMPLETED
                    && !t.getDueDateTime().isBefore(now)
                    && !t.getDueDateTime().isAfter(window)) {
                upcoming.add(t);
            }
        }
        return upcoming;
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream().filter(Task::isOverdue).toList();
    }

    public void persist() {
        storage.saveTasks(tasks);
    }
}
