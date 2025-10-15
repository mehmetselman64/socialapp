package com.example.socialapp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.socialapp.entity.User;
import com.example.socialapp.model.Role;
import com.example.socialapp.repository.UserRepository;

import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User create(String username, String plainPassword, String displayName) {
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
        u.setDisplayName(displayName);
        u.setRole(Role.USER);
        return userRepository.save(u);
    }

    public User createAdminIfNotExists(String username, String plainPassword, String displayName) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setPasswordHash(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
            u.setDisplayName(displayName);
            u.setRole(Role.ADMIN);
            return userRepository.save(u);
        });
    }

    public boolean verifyPassword(User user, String plainPassword) {
        return BCrypt.checkpw(plainPassword, user.getPasswordHash());
    }

    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!verifyPassword(user, currentPassword)) {
            throw new IllegalArgumentException("current password incorrect");
        }
        user.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        userRepository.save(user);
    }

    public void delete(User user) {
        userRepository.delete(user);
    }
}
