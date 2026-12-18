package com.example.smartsocietymcp.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private static final SecretKey KEY = Keys.hmacShaKeyFor(new byte[64]);
    private JwtTokenService service;

    @BeforeEach
    void setUp() {
        service = new JwtTokenService(Encoders.BASE64.encode(KEY.getEncoded()));
    }

    @Test
    void acceptsSignedTokenWithRequiredClaims() {
        String token = token(42L, "user@example.com", new Date(System.currentTimeMillis() - 1_000),
                new Date(System.currentTimeMillis() + 60_000));

        McpAuthenticatedUser user = service.validate(token);

        assertEquals(42L, user.userId());
        assertEquals("user@example.com", user.email());
    }

    @Test
    void rejectsExpiredToken() {
        String token = token(42L, "user@example.com", new Date(System.currentTimeMillis() - 120_000),
                new Date(System.currentTimeMillis() - 60_000));

        assertThrows(RuntimeException.class, () -> service.validate(token));
    }

    @Test
    void rejectsTokenWithoutUserId() {
        String token = Jwts.builder().subject("user@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 1_000))
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(KEY).compact();

        assertThrows(IllegalArgumentException.class, () -> service.validate(token));
    }

    @Test
    void rejectsTokenWithoutExpiration() {
        String token = Jwts.builder().subject("user@example.com").claim("userId", 42L)
                .issuedAt(new Date(System.currentTimeMillis() - 1_000))
                .signWith(KEY).compact();

        assertThrows(IllegalArgumentException.class, () -> service.validate(token));
    }

    @Test
    void rejectsTokenWithBlankSubject() {
        String token = token(42L, " ", new Date(System.currentTimeMillis() - 1_000),
                new Date(System.currentTimeMillis() + 60_000));

        assertThrows(IllegalArgumentException.class, () -> service.validate(token));
    }

    private String token(Long userId, String email, Date issuedAt, Date expiration) {
        return Jwts.builder().subject(email).claim("userId", userId)
                .issuedAt(issuedAt).expiration(expiration).signWith(KEY).compact();
    }
}
