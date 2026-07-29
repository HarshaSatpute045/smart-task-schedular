package com.capstone.scheduler;

/**
 * Represents the priority level of a task.
 * Order matters: HIGH is treated as the most urgent for sorting.
 */
public enum Priority {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    /**
     * Safely parses a string into a Priority, defaulting to MEDIUM
     * if the value is missing or invalid (keeps CSV loading resilient).
     */
    public static Priority fromString(String value) {
        if (value == null) return MEDIUM;
        try {
            return Priority.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MEDIUM;
        }
    }
}
