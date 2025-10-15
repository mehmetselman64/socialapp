package com.example.socialapp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import com.example.socialapp.entity.Token;
import com.example.socialapp.entity.User;
import com.example.socialapp.repository.TokenRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TokenService {

    private final TokenRepository tokenRepository;
    private final long ttlHours;

    public TokenService(TokenRepository tokenRepository, @Value("${app.auth.token-ttl-hours:24}") long ttlHours) {
        this.tokenRepository = tokenRepository;
        this.ttlHours = ttlHours;
    }

    public Token createToken(User user) {
        Token t = new Token();
        t.setUser(user);
        t.setToken(UUID.randomUUID().toString());
        t.setExpiresAt(Instant.now().plus(ttlHours, ChronoUnit.HOURS));
        t.setActive(true);
        return tokenRepository.save(t);
    }

    public Optional<Token> findActive(String tokenStr) {
        Optional<Token> ot = tokenRepository.findByTokenAndActiveTrue(tokenStr);
        if (ot.isPresent()) {
            Token t = ot.get();
            if (t.getExpiresAt() != null && t.getExpiresAt().isAfter(Instant.now())) {
                return Optional.of(t);
            }
            // expired
            t.setActive(false);
            tokenRepository.save(t);
        }
        return Optional.empty();
    }

    public void logout(Token token) {
        token.setActive(false);
        tokenRepository.save(token);
    }
}
