package com.example.socialapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.socialapp.entity.LikeEntity;

public interface LikeRepository extends JpaRepository<LikeEntity, Long> {
    Optional<LikeEntity> findByPostIdAndUserId(Long postId, Long userId);
    long countByPostId(Long postId);
}
