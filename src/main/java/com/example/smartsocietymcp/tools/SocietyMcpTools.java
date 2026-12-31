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

    @McpTool(name="get_society_details",description="Retrieve details for a society the authenticated user is authorized to access.")
    public SocietyResponse getSocietyDetails(Long societyId){return backendRestClient.get().uri("/api/societies/{societyId}",societyId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(SocietyResponse.class);}

    @McpTool(name="get_my_societies",description="Get societies accessible to the authenticated user.")
    public List<SocietyResponse> getMySocieties(){return backendRestClient.get().uri("/api/societies/my").header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(new ParameterizedTypeReference<List<SocietyResponse>>(){});}

    @McpTool(name="get_resident_count",description="Get active resident count for an authorized society.")
    public Long getResidentCount(Long societyId){return backendRestClient.get().uri("/api/societies/{societyId}/residents/count",societyId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(Long.class);}

    @McpTool(name="get_apartments",description="List apartments in an authorized society.")
    public JsonNode getApartments(Long societyId){return backendRestClient.get().uri("/api/societies/{societyId}/apartments",societyId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);}

    @McpTool(name="get_residents_by_apartment",description="List residents in an apartment after backend authorization.")
    public JsonNode getResidentsByApartment(Long apartmentId){return backendRestClient.get().uri("/api/apartments/{apartmentId}/residents",apartmentId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);}

    @McpTool(name="get_resident_details",description="Retrieve a resident after backend authorization.")
    public JsonNode getResidentDetails(Long residentId){return backendRestClient.get().uri("/api/residents/{residentId}",residentId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);}

    @McpTool(name="prepare_resident_registration",description="Prepare and validate a resident registration in the authenticated chat selected society. Does not create. Pass the exact trusted societyId supplied by the AI backend, plus firstName,lastName,accountEmail,optional phone and apartmentNumber. Preserve apartmentNumber literally; spoken forms such as "A dash one zero one" must resolve to A-101, never E-8-101 or 8-101. Never choose or invent societyId.")
    public JsonNode prepareResidentRegistration(Long societyId,String firstName,String lastName,String accountEmail,String phone,String apartmentNumber){
        Long validatedSocietyId = McpToolInputValidator.positiveId(societyId, "societyId");
        String validatedFirstName = McpToolInputValidator.requiredText(firstName, "firstName", 100);
        String validatedLastName = McpToolInputValidator.requiredText(lastName, "lastName", 100);
        String validatedEmail = McpToolInputValidator.email(accountEmail);
        String validatedPhone = McpToolInputValidator.optionalText(phone, "phone", 30);
        String validatedApartment = McpToolInputValidator.apartmentNumber(apartmentNumber);
        return backendRestClient.post().uri("/api/ai/resident-registrations/draft").header("Authorization",McpAuthentication.requireBearerToken())
                .body(new ResidentRegistrationDraftRequest(validatedSocietyId,validatedFirstName,validatedLastName,validatedEmail,validatedPhone,validatedApartment)).retrieve().body(JsonNode.class);
    }

    @McpTool(name="confirm_resident_registration",description="Create a prepared resident only after the user explicitly confirms. Use the registrationId returned by prepare_resident_registration.")
    public JsonNode confirmResidentRegistration(String registrationId){
        String validatedRegistrationId = McpToolInputValidator.registrationId(registrationId);
        return backendRestClient.post().uri("/api/ai/resident-registrations/{registrationId}/confirm",validatedRegistrationId).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);
    }

    @McpTool(name="get_payment_history",description="Search payment history. Optional filters use ISO dates.")
    public JsonNode getPaymentHistory(Long societyId,String status,Long apartmentId,LocalDate fromDate,LocalDate toDate,String search,Integer page,Integer size){
        UriComponentsBuilder uri=UriComponentsBuilder.fromPath("/api/payments/society/{societyId}").queryParam("page",page==null||page<0?0:page).queryParam("size",size==null||size<1?20:Math.min(size,100));
        if(status!=null&&!status.isBlank())uri.queryParam("status",status);if(apartmentId!=null)uri.queryParam("apartmentId",apartmentId);if(fromDate!=null)uri.queryParam("fromDate",fromDate);if(toDate!=null)uri.queryParam("toDate",toDate);if(search!=null&&!search.isBlank())uri.queryParam("search",search.trim());
        return backendRestClient.get().uri(uri.buildAndExpand(societyId).encode().toUri()).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);
    }

    @McpTool(name="get_payment_collection_report",description="Get society collection totals and collection rate. Optional ISO date range.")
    public JsonNode getPaymentCollectionReport(Long societyId,LocalDate fromDate,LocalDate toDate){
        UriComponentsBuilder uri=UriComponentsBuilder.fromPath("/api/payments/society/{societyId}/report");if(fromDate!=null)uri.queryParam("fromDate",fromDate);if(toDate!=null)uri.queryParam("toDate",toDate);
        return backendRestClient.get().uri(uri.buildAndExpand(societyId).encode().toUri()).header("Authorization",McpAuthentication.requireBearerToken()).retrieve().body(JsonNode.class);
    }

    public record ResidentRegistrationDraftRequest(Long societyId,String firstName,String lastName,String accountEmail,String phone,String apartmentNumber){}
}
