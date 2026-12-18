package com.example.smartsocietymcp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
public class JwtTokenService {

    private final SecretKey secretKey;

    public JwtTokenService(@Value("${app.jwt.secret}") String base64Secret) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    }

    public McpAuthenticatedUser validate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object userIdClaim = claims.get("userId");
        String email = claims.getSubject();

        if (!(userIdClaim instanceof Number userIdNumber)
                || userIdNumber.longValue() <= 0
                || email == null
                || email.isBlank()) {
            throw new IllegalArgumentException("Required JWT claims are missing");
        }

        return new McpAuthenticatedUser(userIdNumber.longValue(), email);
    }
}
