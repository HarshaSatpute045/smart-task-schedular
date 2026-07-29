package com.capstone.scheduler;

/**
 * Represents the lifecycle state of a task.
 */
public enum Status {
    PENDING,
    IN_PROGRESS,
    COMPLETED;

    public static Status fromString(String value) {
        if (value == null) return PENDING;
        try {
            return Status.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }
}
