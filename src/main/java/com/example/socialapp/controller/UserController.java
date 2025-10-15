package com.example.socialapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.entity.User;
import com.example.socialapp.service.UserService;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        Optional<User> ou = userService.findById(id);
        if (ou.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "user not found"));
        User u = ou.get();
        return ResponseEntity.ok(Map.of("id", u.getId(), "username", u.getUsername(), "displayName", u.getDisplayName()));
    }

    @PutMapping("/me/password")
    public ResponseEntity<?> changePassword(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                            @RequestBody Map<String,String> body) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        String current = body.get("currentPassword"); String next = body.get("newPassword");
        if (current==null||next==null) return ResponseEntity.badRequest().body(Map.of("message","currentPassword and newPassword required"));
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        try {
            userService.changePassword(ou.get(), current, next);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(400).body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMe(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        userService.delete(ou.get());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/../admin/users/{id}")
    public ResponseEntity<?> adminDelete(@PathVariable Long id) {
        // Note: For simplicity this route path is to be invoked as /api/admin/users/{id}
        return ResponseEntity.status(400).body(Map.of("message","use /api/admin/users/{id} endpoint"));
    }
}
