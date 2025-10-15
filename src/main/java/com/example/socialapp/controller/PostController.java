package com.example.socialapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.socialapp.entity.Post;
import com.example.socialapp.entity.User;
import com.example.socialapp.service.PostService;
import com.example.socialapp.service.UserService;
import com.example.socialapp.service.CommentService;
import com.example.socialapp.service.LikeService;
import com.example.socialapp.entity.Comment;
import com.example.socialapp.entity.LikeEntity;

import java.util.Map;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UserService userService;
    private final CommentService commentService;
    private final LikeService likeService;

    public PostController(PostService postService, UserService userService, CommentService commentService, LikeService likeService) {
        this.postService = postService;
        this.userService = userService;
        this.commentService = commentService;
        this.likeService = likeService;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(postService.findAll());
    }

    @PostMapping("/kayit")
    public ResponseEntity<?> create(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                    @RequestParam(required = false) String imageUrl,
                                    @RequestParam(required = false) String description) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<User> ou = userService.findById(currentUserId);
        if (ou.isEmpty()) return ResponseEntity.status(404).build();
        Post p = new Post();
        p.setAuthor(ou.get());
        p.setImageUrl(imageUrl);
        p.setDescription(description);
        Post saved = postService.save(p);
        return ResponseEntity.ok(Map.of("id", saved.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Optional<Post> op = postService.findById(id);
        if (op.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","post not found"));
        Post p = op.get();
        List<Comment> comments = commentService.findByPostId(p.getId());
        long likes = likeService.countByPostId(p.getId());
        return ResponseEntity.ok(Map.of("id", p.getId(), "authorId", p.getAuthor().getId(), "description", p.getDescription(), "imageUrl", p.getImageUrl(), "views", p.getViewsCount(), "likes", likes, "comments", comments));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                    @PathVariable Long id,
                                    @RequestBody Map<String,String> body) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Post> op = postService.findById(id);
        if (op.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","post not found"));
        Post p = op.get();
        Optional<User> cu = userService.findById(currentUserId);
        if (cu.isEmpty()) return ResponseEntity.status(404).build();
        boolean isAdmin = cu.get().getRole() == com.example.socialapp.model.Role.ADMIN;
        if (!isAdmin && !p.getAuthor().getId().equals(currentUserId)) return ResponseEntity.status(403).build();
        if (body.containsKey("description")) p.setDescription(body.get("description"));
        if (body.containsKey("imageUrl")) p.setImageUrl(body.get("imageUrl"));
        postService.save(p);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@RequestAttribute(name = "currentUserId", required = false) Long currentUserId,
                                    @PathVariable Long id) {
        if (currentUserId == null) return ResponseEntity.status(401).build();
        Optional<Post> op = postService.findById(id);
        if (op.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","post not found"));
        Post p = op.get();
        Optional<User> cu = userService.findById(currentUserId);
        if (cu.isEmpty()) return ResponseEntity.status(404).build();
        boolean isAdmin = cu.get().getRole() == com.example.socialapp.model.Role.ADMIN;
        if (!isAdmin && !p.getAuthor().getId().equals(currentUserId)) return ResponseEntity.status(403).build();
        postService.delete(p);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<?> view(@PathVariable Long id) {
        Optional<Post> op = postService.findById(id);
        if (op.isEmpty()) return ResponseEntity.status(404).body(Map.of("message","post not found"));
        postService.incrementViews(op.get());
        return ResponseEntity.noContent().build();
    }
}
