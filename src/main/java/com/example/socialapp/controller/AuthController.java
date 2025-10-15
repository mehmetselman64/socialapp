package com.example.socialapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.entity.User;
import com.example.socialapp.entity.Token;
import com.example.socialapp.service.UserService;
import com.example.socialapp.service.TokenService;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;

    public AuthController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String displayName = body.getOrDefault("displayName", username);
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "username and password required"));
        }
        if (userService.findByUsername(username).isPresent()) {
            return ResponseEntity.status(409).body(Map.of("message", "username exists"));
        }
        User u = userService.create(username, password, displayName);
        return ResponseEntity.ok(Map.of("id", u.getId(), "username", u.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "username and password required"));
        }
        Optional<User> ou = userService.findByUsername(username);
        if (ou.isEmpty() || !userService.verifyPassword(ou.get(), password)) {
            return ResponseEntity.status(401).body(Map.of("message", "invalid credentials"));
        }
        Token token = tokenService.createToken(ou.get());
        return ResponseEntity.ok(Map.of("accessToken", token.getToken(), "expiresAt", token.getExpiresAt().toString(), "user", Map.of("id", ou.get().getId(), "username", ou.get().getUsername(), "role", ou.get().getRole().name())));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(name = "Authorization", required = false) String auth) {
        if (auth != null && auth.startsWith("Bearer ")) {
            String tokenStr = auth.substring(7);
            Optional<Token> ot = tokenService.findActive(tokenStr);
            if (ot.isPresent()) {
                tokenService.logout(ot.get());
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.status(401).body(Map.of("message", "invalid token"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        User u = ou.get();
        return ResponseEntity.ok(Map.of("id", u.getId(), "username", u.getUsername(), "displayName", u.getDisplayName(), "role", u.getRole().name()));
    }
}
