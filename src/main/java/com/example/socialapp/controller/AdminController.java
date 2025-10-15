package com.example.socialapp.controller;

import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.service.UserService;
import com.example.socialapp.entity.User;

import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }


    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                        @PathVariable Long id) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<User> adminOpt = userService.findById(currentUserId);
        if (adminOpt.isEmpty() || adminOpt.get().getRole() != com.example.socialapp.model.Role.ADMIN) {
            return ResponseEntity.status(403).body(java.util.Map.of("message","forbidden"));
        }
        Optional<User> ou = userService.findById(id);
        if (ou.isEmpty()) return ResponseEntity.status(404).body(java.util.Map.of("message","user not found"));
        userService.delete(ou.get());
        return ResponseEntity.noContent().build();
    }
}
