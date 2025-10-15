package com.example.socialapp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.socialapp.entity.Post;
import com.example.socialapp.repository.PostRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PostService {
    private final PostRepository repo;
    public PostService(PostRepository repo) { this.repo = repo; }
    public Post save(Post p) { return repo.save(p); }
    public Optional<Post> findById(Long id) { return repo.findById(id); }
    public List<Post> findAll() { return repo.findAllByOrderByCreatedAtDesc(); }
    public void delete(Post p) { repo.delete(p); }
    public void incrementViews(Post p) {
        p.setViewsCount(p.getViewsCount()+1);
        repo.save(p);
    }
}
