package com.example.smartsocietymcp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtTokenService {

    private final SecretKey secretKey;

    public JwtTokenService(@Value("${app.jwt.secret}") String base64Secret) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    }

    public McpAuthenticatedUser validate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .clockSkewSeconds(60)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object userIdClaim = claims.get("userId");
        String email = claims.getSubject();
        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        if (!(userIdClaim instanceof Number userIdNumber)
                || userIdNumber.longValue() <= 0
                || userIdNumber.doubleValue() != userIdNumber.longValue()
                || email == null
                || email.isBlank()
                || issuedAt == null
                || expiration == null
                || !expiration.after(issuedAt)
                || issuedAt.after(new Date(System.currentTimeMillis() + 60_000))) {
            throw new IllegalArgumentException("Required or valid JWT claims are missing");
        }

        return new McpAuthenticatedUser(userIdNumber.longValue(), email);
    }
}
