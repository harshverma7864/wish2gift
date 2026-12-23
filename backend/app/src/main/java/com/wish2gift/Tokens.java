package com.wish2gift;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class Tokens {

    private final SecretKey key;

    /** JWT_SECRET has no default on purpose; keys under 32 bytes are rejected at startup. */
    public Tokens(@Value("${app.jwt-secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    String issue(UUID userId) {
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + Duration.ofDays(7).toMillis()))
                .signWith(key)
                .compact();
    }

    /** The only source of the caller's identity. */
    UUID require(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                return UUID.fromString(Jwts.parser().verifyWith(key).build()
                        .parseSignedClaims(authorization.substring(7)).getPayload().getSubject());
            } catch (JwtException | IllegalArgumentException ignored) {
                // falls through to 401
            }
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in again");
    }
}
