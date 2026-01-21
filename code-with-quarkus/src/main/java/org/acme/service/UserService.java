package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.entity.User;
import org.mindrot.jbcrypt.BCrypt;

@ApplicationScoped
public class UserService {
    
    @Transactional
    public User createUser(String username, String password, String email) {
        if (User.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        if (User.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(username, hashedPassword, email);
        user.persist();
        return user;
    }
    
    public User authenticateUser(String username, String password) {
        User user = User.findByUsername(username);
        if (user != null && BCrypt.checkpw(password, user.password)) {
            return user;
        }
        return null;
    }
    
    public User findByUsername(String username) {
        return User.findByUsername(username);
    }
    
    public boolean validatePassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}