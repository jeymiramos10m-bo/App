package gestor;

import java.io.Serializable;
import java.time.LocalDate;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private int priority;
    private boolean completed;
    private int projectId;

    public Task(int id, String title, String description, LocalDate dueDate, int priority, int projectId) {
        this.id = id; this.title = title; this.description = description;
        this.dueDate = dueDate; this.priority = priority; this.projectId = projectId;
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public int getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public int getProjectId() { return projectId; }
    public void setTitle(String v) { title = v; }
    public void setDescription(String v) { description = v; }
    public void setDueDate(LocalDate v) { dueDate = v; }
    public void setPriority(int v) { priority = v; }
    public void setCompleted(boolean v) { completed = v; }
    public void setProjectId(int v) { projectId = v; }
    @Override public String toString() {
        return String.format("#%d | %s | %s | Prioridad %d | %s", id, title,
                dueDate, priority, completed ? "Completada" : "Pendiente");
    }
}
