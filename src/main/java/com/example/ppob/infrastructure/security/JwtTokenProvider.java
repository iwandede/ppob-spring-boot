package com.example.ppob.infrastructure.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtTokenProvider {

    private final Key key;
    private final long validityInMs;
    private final String refreshTokenSecret;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long validityInMs,
            @Value("${jwt.refresh-token-secret}") String refreshTokenSecret) {

        if (secret.length() < 32) {
            throw new IllegalArgumentException("JWT secret key must be at least 32 characters long");
        }

        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.validityInMs = validityInMs;
        this.refreshTokenSecret = refreshTokenSecret;
    }

    public String generateToken(String id) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityInMs);

        try {
            return Jwts.builder()
                    .setSubject(id)
                    .setIssuedAt(now)
                    .setExpiration(expiry)
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    public String getIdFromToken(String token) {
        try {
            return Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody().getSubject();
        } catch (Exception e) {
            System.out.println(String.format("Error extracting id from token: %s", e.getMessage()));
            throw new RuntimeException("Failed to extract id from token", e);
        }
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println(String.format("Invalid JWT token: %s", e.getMessage()));
            return false;
        }
    }

    /**
     * Generate refresh token for user
     */
    public String generateRefreshToken(String id) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityInMs);

        String refreshToken = Jwts.builder()
                .setSubject(id)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(Keys.hmacShaKeyFor(refreshTokenSecret
                        .getBytes()), SignatureAlgorithm.HS256)
                .compact();
        return refreshToken;
    }

    public long getValidityInMs() {
        return validityInMs;
    }

    public long getAccessTokenExpirationTime() {
        return validityInMs;
    }
}
