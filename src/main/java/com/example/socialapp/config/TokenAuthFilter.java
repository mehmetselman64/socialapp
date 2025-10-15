package com.example.socialapp.config;

import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import com.example.socialapp.service.TokenService;
import com.example.socialapp.entity.Token;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

@Component
@Order(1)
public class TokenAuthFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    public TokenAuthFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        if (path.startsWith("/api/auth/signup") || path.startsWith("/api/auth/login") || ("GET".equals(request.getMethod()) && path.startsWith("/api/posts"))) {
            return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String tokenStr = auth.substring(7);
            Optional<Token> tok = tokenService.findActive(tokenStr);
            if (tok.isPresent()) {
                request.setAttribute("currentUserId", tok.get().getUser().getId());
                filterChain.doFilter(request, response);
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"timestamp\":\"" + java.time.Instant.now().toString() + "\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or missing token\",\"path\":\"" + request.getRequestURI() + "\"}"); 
    }
}
