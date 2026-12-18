package com.example.smartsocietymcp.tools;

import com.example.smartsocietymcp.dto.SocietyResponse;
import com.example.smartsocietymcp.security.McpAuthentication;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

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
}
