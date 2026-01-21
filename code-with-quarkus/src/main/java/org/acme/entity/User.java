package org.acme.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.runtime.annotations.RegisterForReflection;
import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@UserDefinition
@RegisterForReflection
public class User extends PanacheEntity {
    
    @Username
    @Column(unique = true, nullable = false)
    public String username;
    
    @Password
    @Column(nullable = false)
    @JsonIgnore
    public String password;
    
    @Roles
    @Column(nullable = false)
    public String roles = "user";
    
    @Column(nullable = false)
    public String email;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    public List<Task> tasks;
    
    public User() {}
    
    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.createdAt = LocalDateTime.now();
    }
    
    public static User findByUsername(String username) {
        return find("username", username).firstResult();
    }
    
    public static boolean existsByUsername(String username) {
        return count("username", username) > 0;
    }
    
    public static boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }
}