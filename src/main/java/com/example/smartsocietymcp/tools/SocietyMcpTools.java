package com.example.smartsocietymcp.tools;

import com.example.smartsocietymcp.dto.SocietyResponse;
import com.example.smartsocietymcp.security.McpAuthentication;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SocietyMcpTools {

    private final RestClient backendRestClient;

    @McpTool(
            name = "get_society_details",
            description = "Retrieve details for a society the authenticated user is authorized to access."
    )
    public SocietyResponse getSocietyDetails(Long societyId) {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/societies/{societyId}", societyId)
                .header("Authorization", authorization)
                .retrieve()
                .body(SocietyResponse.class);
    }

    @McpTool(
            name = "get_my_societies",
            description = "Get the societies accessible to the currently authenticated user."
    )
    public List<SocietyResponse> getMySocieties() {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/societies/my")
                .header("Authorization", authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<List<SocietyResponse>>() {
                });
    }

    @McpTool(
            name = "get_resident_count",
            description = "Get the number of active residents in a society the authenticated user is authorized to access."
    )
    public Long getResidentCount(Long societyId) {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/societies/{societyId}/residents/count", societyId)
                .header("Authorization", authorization)
                .retrieve()
                .body(Long.class);
    }

    @McpTool(
            name = "get_apartments",
            description = "List apartments in a society the authenticated user is authorized to access. Returns apartment IDs, apartment numbers and floor information."
    )
    public JsonNode getApartments(Long societyId) {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/societies/{societyId}/apartments", societyId)
                .header("Authorization", authorization)
                .retrieve()
                .body(JsonNode.class);
    }

    @McpTool(
            name = "get_residents_by_apartment",
            description = "List residents registered in an apartment. The backend verifies that the authenticated user can access the apartment's society."
    )
    public JsonNode getResidentsByApartment(Long apartmentId) {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/apartments/{apartmentId}/residents", apartmentId)
                .header("Authorization", authorization)
                .retrieve()
                .body(JsonNode.class);
    }

    @McpTool(
            name = "get_resident_details",
            description = "Retrieve one resident's details. The backend verifies the authenticated user's access to the resident's society."
    )
    public JsonNode getResidentDetails(Long residentId) {
        String authorization = McpAuthentication.requireBearerToken();

        return backendRestClient.get()
                .uri("/api/residents/{residentId}", residentId)
                .header("Authorization", authorization)
                .retrieve()
                .body(JsonNode.class);
    }

    @McpTool(
            name = "get_payment_history",
            description = "Search payment history for a society the authenticated user can access. Optional filters: status, apartmentId, fromDate and toDate (ISO YYYY-MM-DD), search text, page and size."
    )
    public JsonNode getPaymentHistory(
            Long societyId,
            String status,
            Long apartmentId,
            LocalDate fromDate,
            LocalDate toDate,
            String search,
            Integer page,
            Integer size) {

        String authorization = McpAuthentication.requireBearerToken();
        UriComponentsBuilder uri = UriComponentsBuilder
                .fromPath("/api/payments/society/{societyId}")
                .queryParam("page", page == null || page < 0 ? 0 : page)
                .queryParam("size", size == null || size < 1 ? 20 : Math.min(size, 100));

        if (status != null && !status.isBlank()) uri.queryParam("status", status);
        if (apartmentId != null) uri.queryParam("apartmentId", apartmentId);
        if (fromDate != null) uri.queryParam("fromDate", fromDate);
        if (toDate != null) uri.queryParam("toDate", toDate);
        if (search != null && !search.isBlank()) uri.queryParam("search", search.trim());

        return backendRestClient.get()
                .uri(uri.buildAndExpand(societyId).encode().toUri())
                .header("Authorization", authorization)
                .retrieve()
                .body(JsonNode.class);
    }

    @McpTool(
            name = "get_payment_collection_report",
            description = "Get society payment collection totals, collected amount, outstanding amount, overdue amount and collection rate. Optional date range uses ISO YYYY-MM-DD."
    )
    public JsonNode getPaymentCollectionReport(
            Long societyId,
            LocalDate fromDate,
            LocalDate toDate) {

        String authorization = McpAuthentication.requireBearerToken();
        UriComponentsBuilder uri = UriComponentsBuilder
                .fromPath("/api/payments/society/{societyId}/report");

        if (fromDate != null) uri.queryParam("fromDate", fromDate);
        if (toDate != null) uri.queryParam("toDate", toDate);

        return backendRestClient.get()
                .uri(uri.buildAndExpand(societyId).encode().toUri())
                .header("Authorization", authorization)
                .retrieve()
                .body(JsonNode.class);
    }
}
