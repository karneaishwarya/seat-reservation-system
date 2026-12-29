package com.example.seatreservation.service;

import com.example.seatreservation.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration) {

        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.expiration = expiration;
    }

    public String generateToken(User user) {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()

                // Subject of the token
                .subject(user.getEmail())

                // Custom claims
                .claim("userId", user.getId())
                .claim("role", user.getRole())

                // Token creation time
                .issuedAt(new Date(currentTime))

                // Token expiry time
                .expiration(
                        new Date(currentTime + expiration)
                )

                // Sign the token
                .signWith(secretKey)

                // Generate final JWT string
                .compact();
    }
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public String extractEmail(String token) {

        return extractAllClaims(token).getSubject();
    }
    public Long extractUserId(String token) {

        return extractAllClaims(token)
                .get("userId", Long.class);
    }
    public String extractRole(String token) {

        return extractAllClaims(token)
                .get("role", String.class);
    }
    public boolean isTokenValid(String token) {

        try {
            extractAllClaims(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}