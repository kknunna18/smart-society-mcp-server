
package com.example.smartsocietymcp.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ReadListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

public class McpToolJwtAuthenticationFilter extends OncePerRequestFilter {

    private static final int MAX_MCP_REQUEST_BYTES = 1_048_576;

    private static final Set<String> PUBLIC_BOOTSTRAP_METHODS = Set.of(
            "initialize",
            "notifications/initialized",
            "ping",
            "tools/list",
            "resources/list",
            "resources/templates/list",
            "prompts/list"
    );

    private final JwtTokenService jwtTokenService;
    private final ObjectMapper objectMapper;

    public McpToolJwtAuthenticationFilter(
            JwtTokenService jwtTokenService,
            ObjectMapper objectMapper) {

        this.jwtTokenService = jwtTokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        if (!"/mcp".equals(request.getServletPath())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Allow Streamable HTTP SSE connection.
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpServletRequest requestToUse = request;
        String mcpMethod = "";
        byte[] requestBody = new byte[0];

        if ("POST".equalsIgnoreCase(request.getMethod())) {

            requestBody = request.getInputStream()
                    .readNBytes(MAX_MCP_REQUEST_BYTES + 1);

            if (requestBody.length > MAX_MCP_REQUEST_BYTES) {
                response.sendError(
                        HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                        "MCP request is too large"
                );
                return;
            }

            requestToUse = new CachedBodyRequest(request, requestBody);
            mcpMethod = extractMethod(requestBody);
        }

        boolean bootstrapRequest =
                PUBLIC_BOOTSTRAP_METHODS.contains(mcpMethod);

        // First check the HTTP Authorization header.
        String authorizationHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        // If absent, read the JWT from the MCP tool-call metadata.
        if (authorizationHeader == null
                || authorizationHeader.isBlank()) {

            authorizationHeader =
                    extractAuthorizationFromMeta(requestBody);
        }

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")
                || authorizationHeader.length() <= 7) {

            if (bootstrapRequest) {
                filterChain.doFilter(requestToUse, response);
                return;
            }

            unauthorized(response);
            return;
        }

        McpAuthenticatedUser user;

        try {
            String token =
                    authorizationHeader.substring(7).trim();

            user = jwtTokenService.validate(token);

        } catch (JwtException | IllegalArgumentException exception) {
            unauthorized(response);
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        authorizationHeader,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_MCP_USER")
                        )
                );

        SecurityContext securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        try {
            filterChain.doFilter(requestToUse, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String extractMethod(byte[] requestBody) {
        try {
            JsonNode root = objectMapper.readTree(requestBody);
            return root.path("method").asText("");
        } catch (IOException exception) {
            return "";
        }
    }

    private String extractAuthorizationFromMeta(byte[] requestBody) {

        if (requestBody == null || requestBody.length == 0) {
            return null;
        }

        try {
            JsonNode root = objectMapper.readTree(requestBody);

            // MCP tool-call metadata is inside params._meta.
            JsonNode metadata =
                    root.path("params").path("_meta");

            // Fallback for a top-level _meta representation.
            if (metadata.isMissingNode()) {
                metadata = root.path("_meta");
            }

            JsonNode authorization =
                    metadata.path("authorization");

            if (authorization.isTextual()) {
                return authorization.asText();
            }

        } catch (IOException exception) {
            return null;
        }

        return null;
    }

    private void unauthorized(HttpServletResponse response)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.getWriter().write(
                "{\"error\":\"unauthorized\","
                        + "\"message\":\"A valid bearer token is required "
                        + "to invoke MCP tools.\"}"
        );
    }

    private static final class CachedBodyRequest
            extends HttpServletRequestWrapper {

        private final byte[] body;

        private CachedBodyRequest(
                HttpServletRequest request,
                byte[] body) {

            super(request);
            this.body = body;
        }

        @Override
        public ServletInputStream getInputStream() {

            ByteArrayInputStream input =
                    new ByteArrayInputStream(body);

            return new ServletInputStream() {

                @Override
                public int read() {
                    return input.read();
                }

                @Override
                public boolean isFinished() {
                    return input.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(
                        ReadListener readListener) {
                    throw new UnsupportedOperationException(
                            "Asynchronous request reading is not supported"
                    );
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(
                    new InputStreamReader(
                            getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );
        }

        @Override
        public int getContentLength() {
            return body.length;
        }

        @Override
        public long getContentLengthLong() {
            return body.length;
        }
    }
}
