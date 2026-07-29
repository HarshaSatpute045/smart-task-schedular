package com.capstone.scheduler;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing tasks to a CSV file on disk.
 * Keeps all file-I/O concerns isolated from the business logic in TaskManager.
 */
public class FileStorage {

    private final String filePath;

    public FileStorage(String filePath) {
        this.filePath = filePath;
    }

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return tasks; // fresh start, nothing to load yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) { // skip header row
                    firstLine = false;
                    continue;
                }
                if (line.isBlank()) continue;
                try {
                    tasks.add(Task.fromCsvLine(line));
                } catch (Exception e) {
                    System.out.println("Skipping corrupted line in data file: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read data file (" + e.getMessage() + "). Starting empty.");
        }
        return tasks;
    }

    public void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,title,description,dueDateTime,priority,status,reminderSent");
            writer.newLine();
            for (Task task : tasks) {
                writer.write(task.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving tasks to file: " + e.getMessage());
        }
    }
}
