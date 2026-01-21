package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.entity.Task;
import org.acme.entity.User;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class TaskService {
    
    @Transactional
    public Task createTask(String title, String description, User user) {
        Task task = new Task(title, description, user);
        task.persist();
        return task;
    }
    
    public List<Task> getUserTasks(User user) {
        return Task.findByUser(user);
    }
    
    public List<Task> getUserTasksByStatus(User user, Task.TaskStatus status) {
        return Task.findByUserAndStatus(user, status);
    }
    
    public Task getTaskById(Long taskId, User user) {
        Task task = Task.findById(taskId);
        if (task != null && task.user.id.equals(user.id)) {
            return task;
        }
        return null;
    }
    
    @Transactional
    public Task updateTask(Long taskId, String title, String description, Task.TaskStatus status, LocalDateTime dueDate, User user) {
        Task task = getTaskById(taskId, user);
        if (task == null) {
            throw new IllegalArgumentException("Task not found or access denied");
        }
        
        if (title != null) task.title = title;
        if (description != null) task.description = description;
        if (status != null) task.status = status;
        if (dueDate != null) task.dueDate = dueDate;
        
        task.persist();
        return task;
    }
    
    @Transactional
    public boolean deleteTask(Long taskId, User user) {
        Task task = getTaskById(taskId, user);
        if (task == null) {
            return false;
        }
        
        task.delete();
        return true;
    }
}