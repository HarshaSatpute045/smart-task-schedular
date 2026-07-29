# Smart Task Scheduler & Workflow Automation Engine

A console-based Java application that lets you create, prioritize, and track
tasks, with a background "automation engine" that watches for tasks due soon
and flags overdue ones — without you having to check manually.

## Features
- **Add / View / Complete / Remove tasks** through a simple menu
- **Priority-based scheduling** — tasks are sorted by priority (HIGH → LOW),
  then by nearest due date
- **Automated reminders** — a background thread checks every 30 seconds and
  prints an alert for any task due within the next 60 minutes (each task is
  only alerted once)
- **Overdue detection** — tasks past their due date and not completed are
  flagged automatically
- **CSV persistence** — all tasks are saved to `tasks.csv` so your data
  survives between runs, no database required

## Project Structure
```
SmartTaskScheduler/
└── src/com/capstone/scheduler/
    ├── Task.java             # Data model + CSV serialization
    ├── Priority.java         # HIGH / MEDIUM / LOW enum
    ├── Status.java           # PENDING / IN_PROGRESS / COMPLETED enum
    ├── FileStorage.java      # Reads/writes tasks.csv
    ├── TaskManager.java      # Core business logic (add/remove/sort/query)
    ├── ReminderService.java  # Background thread for automated alerts
    └── Main.java             # CLI menu, entry point
```

## Requirements
- JDK 16 or newer (uses `Stream.toList()` and switch expressions)

## How to Compile & Run
From the `SmartTaskScheduler` folder:

```bash
javac -d out src/com/capstone/scheduler/*.java
java -cp out com.capstone.scheduler.Main
```

A `tasks.csv` file will be created automatically in the folder you run it
from — that's your persistent storage.

## Sample Usage
```
=== Smart Task Scheduler & Workflow Automation Engine ===

--------------------------------------
1. Add Task
2. View All Tasks (sorted by priority/schedule)
3. Mark Task as Completed
4. Remove Task
5. View Overdue Tasks
0. Exit
Choose an option: 1
Title: Submit capstone report
Description: Final PDF upload to portal
Due date/time (yyyy-MM-dd HH:mm): 2026-08-01 18:00
Priority (HIGH / MEDIUM / LOW): HIGH
Task added: #1   [PENDING    ][HIGH  ] Submit capstone report   due: 2026-08-01 18:00
```

## Design Notes (useful for your viva/demo)
- **Separation of concerns**: `FileStorage` only knows about files,
  `TaskManager` only knows business rules, `ReminderService` only knows
  timing — `Main` just wires them together. This is the structure to
  highlight if asked "why did you design it this way?"
- **Workflow automation angle**: the `ReminderService` runs on its own
  daemon thread using a `ScheduledExecutorService`, independent of the menu
  loop — that's what makes it "automation" rather than a plain to-do list.
- **Resilience**: corrupted CSV lines are skipped with a warning instead of
  crashing the whole app; unknown priority/status values in the file
  default safely instead of throwing.

## Possible Extensions (if you want to go further)
- Add task **dependencies** (task B can't start until task A is completed)
  to lean further into the "workflow automation" title
- Swap console I/O for a Java Swing GUI
- Replace CSV with a real database (JDBC + MySQL/SQLite)
- Add email/desktop notifications instead of console prints
