package org.acme.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
 
@Entity
@Table(name = "tasks")
@RegisterForReflection
public class Task extends PanacheEntity {
    
    @Column(nullable = false)
    public String title;
    
    @Column(length = 1000)
    public String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public TaskStatus status = TaskStatus.TODO;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    public LocalDateTime updatedAt;
    
    @Column(name = "due_date")
    public LocalDateTime dueDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    public User user;
    
    public Task() {}
    
    public Task(String title, String description, User user) {
        this.title = title;
        this.description = description;
        this.user = user;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public static List<Task> findByUser(User user) {
        return list("user", user);
    }
    
    public static List<Task> findByUserAndStatus(User user, TaskStatus status) {
        return list("user = ?1 and status = ?2", user, status);
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public enum TaskStatus {
        TODO, IN_PROGRESS, DONE
    }
}