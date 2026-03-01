package com.insurance.approval;

import com.insurance.approval.controller.ApprovalController;
import com.insurance.approval.service.ApprovalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ApprovalController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class
})
public class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApprovalService approvalService;

    @Test
    @WithMockUser(username = "officer", authorities = {"ROLE_OFFICER"})
    public void testApproveClaim() throws Exception {
        when(approvalService.approveClaim(anyLong(), anyString())).thenReturn("Claim approved successfully");

        mockMvc.perform(put("/approve/1")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Claim approved successfully"));
    }

    @Test
    @WithMockUser(username = "officer", authorities = {"ROLE_OFFICER"})
    public void testRejectClaim() throws Exception {
        when(approvalService.rejectClaim(anyLong(), anyString())).thenReturn("Claim rejected successfully");

        mockMvc.perform(put("/approve/1/reject")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Claim rejected successfully"));
    }
}
