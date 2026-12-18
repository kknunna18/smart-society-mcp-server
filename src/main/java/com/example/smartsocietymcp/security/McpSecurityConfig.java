package com.example.smartsocietymcp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class McpSecurityConfig {

    @Bean
    public McpToolJwtAuthenticationFilter mcpToolJwtAuthenticationFilter(
            JwtTokenService jwtTokenService,
            ObjectMapper objectMapper) {
        return new McpToolJwtAuthenticationFilter(jwtTokenService, objectMapper);
    }

    @Bean
    public FilterRegistrationBean<McpToolJwtAuthenticationFilter> disableContainerRegistration(
            McpToolJwtAuthenticationFilter filter) {
        FilterRegistrationBean<McpToolJwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            McpToolJwtAuthenticationFilter mcpToolJwtAuthenticationFilter) throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // MCP bootstrap and tool discovery are needed when the Spring AI client starts.
                // The custom filter separately requires a valid JWT for every non-bootstrap call.
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/mcp", "/mcp/**").permitAll()
                        .anyRequest().denyAll())
                .addFilterBefore(mcpToolJwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
