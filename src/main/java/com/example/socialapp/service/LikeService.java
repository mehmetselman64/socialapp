package com.example.socialapp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.socialapp.entity.LikeEntity;
import com.example.socialapp.entity.Post;
import com.example.socialapp.entity.User;
import com.example.socialapp.repository.LikeRepository;

import java.util.Optional;

@Service
@Transactional
public class LikeService {
    private final LikeRepository repo;
    public LikeService(LikeRepository repo) { this.repo = repo; }

    public Optional<LikeEntity> findByPostAndUser(Post post, User user) {
        return repo.findByPostIdAndUserId(post.getId(), user.getId());
    }

    public LikeEntity create(Post post, User user) {
        LikeEntity l = new LikeEntity();
        l.setPost(post);
        l.setUser(user);
        LikeEntity saved = repo.save(l);
        post.setLikesCount(post.getLikesCount() + 1);
        return saved;
    }

    public void delete(LikeEntity like) {
        repo.delete(like);
    }

    public long countByPostId(Long postId) { return repo.countByPostId(postId); }
}
