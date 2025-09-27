package com.hc.astronaut;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;

// =================== Main Application ===================
public class AstronautScheduleApp {
    private static final Logger logger = Logger.getLogger(AstronautScheduleApp.class.getName());

    public static void main(String[] args) {
        var scanner = new Scanner(System.in);
        var manager = ScheduleManager.getInstance();
        manager.addObserver(new ConflictNotifier());

        System.out.println("Astronaut Daily Schedule Organizer. Type 'help' then press Enter. Type 'exit' to quit.");
        String command = "";

        // Input driven loop -- NOT while(true)
        while (!"exit".equalsIgnoreCase(command)) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) break;
            command = scanner.nextLine().trim();
            if (command.isEmpty()) continue;

            var parts = command.split("\\s+", 2);
            var action = parts[0].toLowerCase();

            try {
                switch (action) {
                    case "help" -> printHelp();
                    case "add" -> {
                        // Expected format: add|description|HH:MM|HH:MM|priority
                        if (parts.length < 2) { System.out.println("Usage: add|description|HH:MM|HH:MM|priority"); break; }
                        var fields = parts[1].split("\\|");
                        if (fields.length < 4) { System.out.println("Usage: add|description|HH:MM|HH:MM|priority"); break; }
                        var task = TaskFactory.create(fields[0], fields[1], fields[2], fields[3]);
                        if (manager.addTask(task)) System.out.println("Task added successfully. No conflicts.");
                    }
                    case "remove" -> {
                        if (parts.length < 2) { System.out.println("Usage: remove|description"); break; }
                        var removed = manager.removeTask(parts[1]);
                        System.out.println(removed ? "Task removed successfully." : "Error: Task not found.");
                    }
                    case "view" -> {
                        List<Task> list = manager.listTasks();
                        if (list.isEmpty()) System.out.println("No tasks scheduled for the day.");
                        else list.forEach(System.out::println);
                    }
                    case "exit" -> { /* loop condition will cause exit */ }
                    default -> System.out.println("Unknown command. Type 'help' to see commands.");
                }
            } catch (Exception e) {
                logger.severe("Error: " + e.getMessage());
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Exiting. Goodbye.");
        scanner.close();
    }

    private static void printHelp() {
        System.out.println("Commands:");
        System.out.println(" add|description|HH:MM|HH:MM|priority  — add a task");
        System.out.println(" remove|description                   — remove a task by description");
        System.out.println(" view                                 — view all tasks sorted by start time");
        System.out.println(" help                                 — show this help");
        System.out.println(" exit                                 — exit app");
    }
}

// =================== Conflict Notifier ===================
class ConflictNotifier implements TaskObserver {
    private static final Logger logger = Logger.getLogger(ConflictNotifier.class.getName());

    @Override
    public void onConflict(Task newTask, Task existingTask) {
        logger.warning("Conflict detected: new task " + newTask + " conflicts with existing " + existingTask);
        System.out.println("Error: Task conflicts with existing task \"" + existingTask.getDescription() + "\".");
    }
}

// =================== Schedule Manager ===================
class ScheduleManager {
    private static final Logger logger = Logger.getLogger(ScheduleManager.class.getName());
    private static ScheduleManager instance;
    private final List<Task> tasks = new ArrayList<>();
    private final List<TaskObserver> observers = new ArrayList<>();

    private ScheduleManager() {}

    public static synchronized ScheduleManager getInstance() {
        if (instance == null) instance = new ScheduleManager();
        return instance;
    }

    public synchronized void addObserver(TaskObserver obs) { observers.add(obs); }

    public synchronized boolean addTask(Task task) {
        for (Task existing : tasks) {
            if (overlaps(existing, task)) {
                observers.forEach(o -> o.onConflict(task, existing));
                return false;
            }
        }
        tasks.add(task);
        logger.info("Task added: " + task);
        return true;
    }

    public synchronized boolean removeTask(String description) {
        var it = tasks.iterator();
        while (it.hasNext()) {
            if (it.next().getDescription().equalsIgnoreCase(description.trim())) {
                it.remove();
                logger.info("Task removed: " + description);
                return true;
            }
        }
        return false;
    }

    public synchronized List<Task> listTasks() {
        var copy = new ArrayList<>(tasks);
        copy.sort(Comparator.comparing(Task::getStart));
        return copy;
    }

    private boolean overlaps(Task a, Task b) {
        return a.getStart().isBefore(b.getEnd()) && b.getStart().isBefore(a.getEnd());
    }
}

// =================== Task ===================
class Task {
    private final String description;
    private final LocalTime start;
    private final LocalTime end;
    private final Priority priority;

    public enum Priority { HIGH, MEDIUM, LOW }

    public Task(String description, LocalTime start, LocalTime end, Priority priority) {
        this.description = description;
        this.start = start;
        this.end = end;
        this.priority = priority;
    }

    public String getDescription() { return description; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public Priority getPriority() { return priority; }

    public static Task fromStrings(String desc, String startStr, String endStr, String priorityStr) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
        var s = LocalTime.parse(startStr, f);
        var e = LocalTime.parse(endStr, f);
        if (!e.isAfter(s)) throw new IllegalArgumentException("End time must be after start time");
        Priority p;
        try {
            p = Priority.valueOf(priorityStr.trim().toUpperCase());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid priority. Use High / Medium / Low");
        }
        return new Task(desc.trim(), s, e, p);
    }

    @Override
    public String toString() {
        var f = DateTimeFormatter.ofPattern("HH:mm");
        return start.format(f) + " - " + end.format(f) + ": " + description + " [" + priority + "]";
    }
}

// =================== Task Factory ===================
class TaskFactory {
    public static Task create(String description, String start, String end, String priority) {
        return Task.fromStrings(description, start, end, priority);
    }
}

// =================== Task Observer ===================
interface TaskObserver {
    void onConflict(Task newTask, Task existingTask);
}
