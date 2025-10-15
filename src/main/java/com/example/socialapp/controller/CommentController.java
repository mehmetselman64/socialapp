package com.example.socialapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.entity.Post;
import com.example.socialapp.entity.Comment;
import com.example.socialapp.entity.User;
import com.example.socialapp.service.PostService;
import com.example.socialapp.service.CommentService;
import com.example.socialapp.service.UserService;

import java.util.Map;
import java.util.Optional;
import java.util.List;

@RestController
public class CommentController {

    private final PostService postService;
    private final CommentService commentService;
    private final UserService userService;

    public CommentController(PostService postService, CommentService commentService, UserService userService) {
        this.postService = postService;
        this.commentService = commentService;
        this.userService = userService;
    }

    @PostMapping("/api/posts/{postId}/comments")
    public ResponseEntity<?> add(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                 @PathVariable Long postId,
                                 @RequestBody Map<String,String> body) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Post> op = postService.findById(postId);
        if (op.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","post not found"));
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        Comment c = new Comment();
        c.setPost(op.get());
        c.setAuthor(ou.get());
        c.setContent(body.get("content"));
        Comment saved = commentService.save(c);
        return ResponseEntity.ok(Map.of("id", saved.getId()));
    }

    @GetMapping("/api/posts/{postId}/comments")
    public ResponseEntity<?> list(@PathVariable Long postId) {
        List<Comment> list = commentService.findByPostId(postId);
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<?> delete(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                    @PathVariable Long id) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Comment> oc = commentService.findById(id);
        if (oc.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","comment not found"));
        Comment c = oc.get();
        Optional<User> cu = userService.findById(currentUserId);
        if (cu.isEmpty()) return ResponseEntity.status(404).build();
        boolean isAdmin = cu.get().getRole() == com.example.socialapp.model.Role.ADMIN;
        boolean isPostOwner = c.getPost().getAuthor().getId().equals(currentUserId);
        boolean isCommentOwner = c.getAuthor().getId().equals(currentUserId);
        if (!(isAdmin || isPostOwner || isCommentOwner)) return ResponseEntity.status(403).build();
        commentService.delete(c);
        return ResponseEntity.noContent().build();
    }
}
