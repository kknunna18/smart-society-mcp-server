package com.example.smartsocietymcp.tools;

import com.example.smartsocietymcp.security.McpAuthenticatedUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class SocietyMcpToolsIntegrationTest {

    private MockRestServiceServer backend;
    private SocietyMcpTools tools;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        backend = MockRestServiceServer.bindTo(builder).build();
        tools = new SocietyMcpTools(builder.build());

        var authentication = new UsernamePasswordAuthenticationToken(
                new McpAuthenticatedUser(23L, "member@example.com"),
                "Bearer integration-test-token",
                java.util.List.of());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void forwardsAuthenticatedTokenWhenListingApartments() {
        backend.expect(requestTo("/api/societies/8/apartments"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer integration-test-token"))
                .andRespond(withSuccess("[{\"id\":91,\"apartmentNumber\":\"A-101\"}]",
                        MediaType.APPLICATION_JSON));

        JsonNode result = tools.getApartments(8L);

        assertEquals("A-101", result.get(0).get("apartmentNumber").asText());
        backend.verify();
    }

    @Test
    void forwardsFiltersAndCapsPaymentHistoryPageSize() {
        backend.expect(requestTo("/api/payments/society/8?page=2&size=100&status=PENDING&apartmentId=91&fromDate=2026-12-01&toDate=2026-12-31&search=December%20maintenance"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer integration-test-token"))
                .andRespond(withSuccess("{\"content\":[],\"totalElements\":0}",
                        MediaType.APPLICATION_JSON));

        JsonNode result = tools.getPaymentHistory(8L, "PENDING", 91L,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "December maintenance", 2, 500);

        assertEquals(0, result.get("totalElements").asInt());
        backend.verify();
    }

    @Test
    void refusesToolExecutionWithoutAuthenticatedMcpContext() {
        SecurityContextHolder.clearContext();

        assertThrows(IllegalStateException.class, () -> tools.getApartments(8L));
        backend.verify();
    }
}
