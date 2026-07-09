package com.example.fama.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @PostConstruct
    public void init() {
        log.info("MAIN secret first10={} len={}",
                secret.substring(0, 10), secret.length());
    }

    public Optional<Claims> parseToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSecretKey()) // ← use local method not jwtConfig
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return Optional.of(claims);
        } catch (Exception e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public String extractEmail(String token) {
        return parseToken(token)
                .map(Claims::getSubject)
                .orElseThrow(() -> new RuntimeException("Invalid token"));
    }

    public Long extractUserId(String token) {
        return parseToken(token)
                .map(c -> Long.parseLong(c.getSubject())) // ← subject is now "1" not email
                .orElseThrow(() -> new RuntimeException("Invalid token"));
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)); // ← explicit UTF-8
    }
}