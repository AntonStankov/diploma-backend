package org.acme.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;
import org.acme.entity.Task;
import java.time.LocalDateTime;

@RegisterForReflection
public class TaskRequest {
    public String title;
    public String description;
    public Task.TaskStatus status;
    public LocalDateTime dueDate;
    
    public TaskRequest() {}
    
    public TaskRequest(String title, String description, Task.TaskStatus status, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.dueDate = dueDate;
    }
}