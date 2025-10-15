package com.example.socialapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.entity.Post;
import com.example.socialapp.entity.LikeEntity;
import com.example.socialapp.entity.User;
import com.example.socialapp.service.PostService;
import com.example.socialapp.service.LikeService;
import com.example.socialapp.service.UserService;

import java.util.Optional;

@RestController
public class LikeController {

    private final PostService postService;
    private final LikeService likeService;
    private final UserService userService;

    public LikeController(PostService postService, LikeService likeService, UserService userService) {
        this.postService = postService;
        this.likeService = likeService;
        this.userService = userService;
    }

    @PostMapping("/api/posts/{postId}/likes")
    public ResponseEntity<?> like(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                  @PathVariable Long postId) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Post> op = postService.findById(postId);
        if (op.isEmpty()) return ResponseEntity.status(404).body(java.util.Map.of("message","post not found"));
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        Optional<LikeEntity> existing = likeService.findByPostAndUser(op.get(), ou.get());
        if (existing.isPresent()) return ResponseEntity.status(409).body(java.util.Map.of("message","already liked"));
        LikeEntity l = likeService.create(op.get(), ou.get());
        postService.save(op.get());
        return ResponseEntity.ok(java.util.Map.of("id", l.getId()));
    }

    @DeleteMapping("/api/posts/{postId}/likes")
    public ResponseEntity<?> unlike(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                    @PathVariable Long postId) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Post> op = postService.findById(postId);
        if (op.isEmpty()) return ResponseEntity.status(404).body(java.util.Map.of("message","post not found"));
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        Optional<LikeEntity> existing = likeService.findByPostAndUser(op.get(), ou.get());
        if (existing.isEmpty()) return ResponseEntity.status(404).body(java.util.Map.of("message","like not found"));
        likeService.delete(existing.get());
        // decrement count safe-guard
        Post p = op.get();
        p.setLikesCount(Math.max(0, p.getLikesCount()-1));
        postService.save(p);
        return ResponseEntity.noContent().build();
    }
}
