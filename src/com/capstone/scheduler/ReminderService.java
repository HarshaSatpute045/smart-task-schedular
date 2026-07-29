package com.capstone.scheduler;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Runs in the background and periodically checks for tasks that are due soon,
 * printing a reminder alert exactly once per task. This is what gives the
 * app its "automation" behaviour instead of being purely a passive list.
 */
public class ReminderService {

    private final TaskManager taskManager;
    private final long checkIntervalSeconds;
    private final long reminderWindowMinutes;
    private ScheduledExecutorService scheduler;

    public ReminderService(TaskManager taskManager, long checkIntervalSeconds, long reminderWindowMinutes) {
        this.taskManager = taskManager;
        this.checkIntervalSeconds = checkIntervalSeconds;
        this.reminderWindowMinutes = reminderWindowMinutes;
    }

    public void start() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "reminder-thread");
            t.setDaemon(true); // don't block JVM shutdown
            return t;
        });
        scheduler.scheduleAtFixedRate(this::checkAndNotify, 0, checkIntervalSeconds, TimeUnit.SECONDS);
    }

    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    private void checkAndNotify() {
        List<Task> upcoming = taskManager.getUpcomingTasks(reminderWindowMinutes);
        for (Task task : upcoming) {
            if (!task.isReminderSent()) {
                System.out.println("\n[REMINDER] Task \"" + task.getTitle() + "\" (Priority: "
                        + task.getPriority() + ") is due at " + task.getDueDateTime() + "!");
                task.setReminderSent(true);
                taskManager.persist();
            }
        }

        List<Task> overdue = taskManager.getOverdueTasks();
        for (Task task : overdue) {
            System.out.println("\n[OVERDUE] Task \"" + task.getTitle() + "\" was due at "
                    + task.getDueDateTime() + " and is still not completed!");
        }
    }
}
