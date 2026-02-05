package com.taskflow.taskflow.service;

import com.taskflow.taskflow.domain.User;
import com.taskflow.taskflow.dto.CreateUserRequest;
import com.taskflow.taskflow.exception.ResourceNotFoundException;
import com.taskflow.taskflow.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UserService {
    
    // Field injection example - NOT RECOMMENDED
    // Problems: Not testable, not immutable, hides dependencies
    // Only shown here to demonstrate the pattern - DON'T USE IN PRODUCTION
    @Autowired
    private UserRepository userRepository;
    
    public User createUser(CreateUserRequest request) {
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setCreatedAt(Instant.now());
        return userRepository.save(user);
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
