package com.insurance.claim;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.claim.controller.ClaimController;
import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ClaimController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class
})
public class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClaimService claimService;

    @Test
    @WithMockUser(username = "testuser", authorities = {"ROLE_CUSTOMER"})
    public void testSubmitClaim() throws Exception {
        ClaimRequest request = new ClaimRequest("POL123", 5000.0, "Accident");
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setPolicyNumber("POL123");
        claim.setAmount(5000.0);
        claim.setReason("Accident");
        claim.setStatus("PENDING");
        claim.setUsername("testuser");

        when(claimService.submitClaim(any(ClaimRequest.class), anyString())).thenReturn(claim);

        mockMvc.perform(post("/claims/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "testuser", authorities = {"ROLE_CUSTOMER"})
    public void testGetAllClaims() throws Exception {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setPolicyNumber("POL123");
        claim.setAmount(5000.0);
        claim.setReason("Accident");
        claim.setStatus("PENDING");
        claim.setUsername("testuser");
        List<Claim> claims = Arrays.asList(claim);

        when(claimService.getAllClaims()).thenReturn(claims);

        mockMvc.perform(get("/claims/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyNumber").value("POL123"));
    }
}
