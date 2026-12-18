package com.example.smartsocietymcp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class McpToolJwtAuthenticationFilterTest {

    private final JwtTokenService jwtTokenService = mock(JwtTokenService.class);
    private final McpToolJwtAuthenticationFilter filter =
            new McpToolJwtAuthenticationFilter(jwtTokenService, new ObjectMapper());

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void allowsAnonymousInitializePostForMcpBootstrap() throws Exception {
        MockHttpServletRequest request = request("POST");
        request.setContent("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\"}".getBytes());
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        verifyNoInteractions(jwtTokenService);
    }

    @Test
    void rejectsAnonymousToolCall() throws Exception {
        MockHttpServletRequest request = request("POST");
        request.setContent("{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/call\"}".getBytes());
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
        verifyNoInteractions(jwtTokenService);
    }

    @Test
    void requiresAuthenticationForSseGet() throws Exception {
        MockHttpServletRequest request = request("GET");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void authenticatesSseGetWithBearerToken() throws Exception {
        MockHttpServletRequest request = request("GET");
        request.addHeader("Authorization", "Bearer signed.jwt.token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenService.validate("signed.jwt.token"))
                .thenReturn(new McpAuthenticatedUser(17L, "resident@example.com"));

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(200, response.getStatus());
        verify(jwtTokenService).validate("signed.jwt.token");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void authenticatesToolCallUsingMcpMetaAuthorization() throws Exception {
        MockHttpServletRequest request = request("POST");
        request.setContent(("{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\","
                + "\"params\":{\"_meta\":{\"authorization\":\"Bearer signed.jwt.token\"}}}").getBytes());
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenService.validate("signed.jwt.token"))
                .thenReturn(new McpAuthenticatedUser(17L, "resident@example.com"));

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(200, response.getStatus());
        verify(jwtTokenService).validate("signed.jwt.token");
    }

    @Test
    void rejectsUnsupportedHttpMethods() throws Exception {
        MockHttpServletRequest request = request("DELETE");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(405, response.getStatus());
        assertEquals("GET, POST", response.getHeader("Allow"));
        verifyNoInteractions(jwtTokenService);
    }

    @Test
    void rejectsInvalidBearerToken() throws Exception {
        MockHttpServletRequest request = request("GET");
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenService.validate("invalid-token"))
                .thenThrow(new IllegalArgumentException("invalid"));

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void rejectsOversizedMcpRequest() throws Exception {
        MockHttpServletRequest request = request("POST");
        request.setContent(new byte[1_048_577]);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(413, response.getStatus());
        verifyNoInteractions(jwtTokenService);
    }

    private MockHttpServletRequest request(String method) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/mcp");
        request.setMethod(method);
        return request;
    }
}
