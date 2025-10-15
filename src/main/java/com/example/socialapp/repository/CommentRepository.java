package com.example.socialapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.socialapp.entity.Comment;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);
}
