package com.example.socialapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
import com.example.socialapp.entity.Token;

public interface TokenRepository extends JpaRepository<Token, UUID> {
    Optional<Token> findByTokenAndActiveTrue(String token);
}
