package com.example.smartsocietymcp.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class McpAuthentication {

    private McpAuthentication() {
    }

    public static String requireBearerToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof McpAuthenticatedUser)
                || !(authentication.getCredentials() instanceof String authorizationHeader)
                || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalStateException("A valid authenticated user token is required.");
        }

        return authorizationHeader;
    }
}
