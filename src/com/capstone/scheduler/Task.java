package com.capstone.scheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Core data model representing a single task in the scheduler.
 */
public class Task {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private String title;
    private String description;
    private LocalDateTime dueDateTime;
    private Priority priority;
    private Status status;
    private boolean reminderSent;

    public Task(int id, String title, String description,
                LocalDateTime dueDateTime, Priority priority, Status status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDateTime = dueDateTime;
        this.priority = priority;
        this.status = status;
        this.reminderSent = false;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getDueDateTime() { return dueDateTime; }
    public void setDueDateTime(LocalDateTime dueDateTime) { this.dueDateTime = dueDateTime; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    public boolean isOverdue() {
        return status != Status.COMPLETED && dueDateTime.isBefore(LocalDateTime.now());
    }

    /**
     * Serializes this task to a single CSV line.
     * Commas inside text fields are escaped so the file never gets corrupted.
     */
    public String toCsvLine() {
        return id + "," +
                escape(title) + "," +
                escape(description) + "," +
                dueDateTime.format(FORMATTER) + "," +
                priority + "," +
                status + "," +
                reminderSent;
    }

    public static Task fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        int id = Integer.parseInt(parts[0].trim());
        String title = unescape(parts[1]);
        String description = unescape(parts[2]);
        LocalDateTime due = LocalDateTime.parse(parts[3].trim(), FORMATTER);
        Priority priority = Priority.fromString(parts[4]);
        Status status = Status.fromString(parts[5]);
        Task task = new Task(id, title, description, due, priority, status);
        if (parts.length > 6) {
            task.setReminderSent(Boolean.parseBoolean(parts[6].trim()));
        }
        return task;
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace(",", ";").replace("\n", " ").trim();
    }

    private static String unescape(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public String toString() {
        String flag = isOverdue() ? "  [OVERDUE]" : "";
        return String.format("#%-3d [%-11s][%-6s] %-25s due: %s%s",
                id, status, priority, title, dueDateTime.format(FORMATTER), flag);
    }
}
