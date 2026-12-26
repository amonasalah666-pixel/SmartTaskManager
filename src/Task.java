import java.time.LocalDate;

public class Task {
    private final int id;
    private String title;
    private String description;
    private String priority;
    private LocalDate dueDate;
    private boolean completed;

    public Task(int id, String title, String description, String priority, LocalDate dueDate) {
        this(id, title, description, priority, dueDate, false);
    }

    public Task(int id, String title, String description, String priority,
                LocalDate dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isCompleted() { return completed; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        return "ID: " + id + "\nTitle: " + title + "\nDescription: " + description
                + "\nPriority: " + priority + "\nDue date: " + dueDate
                + "\nStatus: " + (completed ? "Completed" : "Pending");
    }
}