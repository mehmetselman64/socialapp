package com.example.socialapp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.socialapp.entity.Comment;
import com.example.socialapp.repository.CommentRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CommentService {

    private final CommentRepository repo;
    public CommentService(CommentRepository repo) { this.repo = repo; }
    public Comment save(Comment c) { return repo.save(c); }
    public Optional<Comment> findById(Long id) { return repo.findById(id); }
    public void delete(Comment c) { repo.delete(c); }
    public List<Comment> findByPostId(Long postId) { return repo.findByPostIdOrderByCreatedAtAsc(postId); }
}
