package com.capstone.scheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Smart Task Scheduler & Workflow Automation Engine
 * Entry point: presents a console menu and wires together TaskManager,
 * FileStorage and ReminderService.
 */
public class Main {

    private static final DateTimeFormatter INPUT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        FileStorage storage = new FileStorage("tasks.csv");
        TaskManager taskManager = new TaskManager(storage);

        // Background automation: checks every 30s, warns for tasks due within 60 mins
        ReminderService reminderService = new ReminderService(taskManager, 30, 60);
        reminderService.start();

        System.out.println("=== Smart Task Scheduler & Workflow Automation Engine ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addTask(taskManager);
                case "2" -> viewTasks(taskManager);
                case "3" -> markComplete(taskManager);
                case "4" -> removeTask(taskManager);
                case "5" -> viewOverdue(taskManager);
                case "0" -> {
                    running = false;
                    System.out.println("Saving and exiting. Goodbye!");
                }
                default -> System.out.println("Invalid choice, try again.");
            }
        }

        reminderService.stop();
    }

    private static void printMenu() {
        System.out.println("\n--------------------------------------");
        System.out.println("1. Add Task");
        System.out.println("2. View All Tasks (sorted by priority/schedule)");
        System.out.println("3. Mark Task as Completed");
        System.out.println("4. Remove Task");
        System.out.println("5. View Overdue Tasks");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addTask(TaskManager taskManager) {
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Description: ");
        String description = scanner.nextLine().trim();

        LocalDateTime due = null;
        while (due == null) {
            System.out.print("Due date/time (yyyy-MM-dd HH:mm): ");
            String input = scanner.nextLine().trim();
            try {
                due = LocalDateTime.parse(input, INPUT_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid format. Example: 2026-08-01 14:30");
            }
        }

        Priority priority = null;
        while (priority == null) {
            System.out.print("Priority (HIGH / MEDIUM / LOW): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("HIGH") || input.equalsIgnoreCase("MEDIUM") || input.equalsIgnoreCase("LOW")) {
                priority = Priority.valueOf(input.toUpperCase());
            } else {
                System.out.println("Please enter HIGH, MEDIUM, or LOW.");
            }
        }

        Task task = taskManager.addTask(title, description, due, priority);
        System.out.println("Task added: " + task);
    }

    private static void viewTasks(TaskManager taskManager) {
        List<Task> tasks = taskManager.getTasksSortedBySchedule();
        if (tasks.isEmpty()) {
            System.out.println("No tasks yet. Add one!");
            return;
        }
        System.out.println("\n--- All Tasks (Priority > Due Date) ---");
        for (Task t : tasks) {
            System.out.println(t);
        }
    }

    private static void markComplete(TaskManager taskManager) {
        int id = readTaskId();
        if (taskManager.markComplete(id)) {
            System.out.println("Task #" + id + " marked as completed.");
        } else {
            System.out.println("No task found with that ID.");
        }
    }

    private static void removeTask(TaskManager taskManager) {
        int id = readTaskId();
        if (taskManager.removeTask(id)) {
            System.out.println("Task #" + id + " removed.");
        } else {
            System.out.println("No task found with that ID.");
        }
    }

    private static void viewOverdue(TaskManager taskManager) {
        List<Task> overdue = taskManager.getOverdueTasks();
        if (overdue.isEmpty()) {
            System.out.println("Nothing overdue. You're on track!");
            return;
        }
        System.out.println("\n--- Overdue Tasks ---");
        for (Task t : overdue) {
            System.out.println(t);
        }
    }

    private static int readTaskId() {
        System.out.print("Enter Task ID: ");
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
