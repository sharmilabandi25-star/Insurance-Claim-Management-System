package com.insurance.approval;

import com.insurance.approval.service.ApprovalService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ApprovalServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ApprovalService approvalService;

    @Test
    public void testApproveClaim() {
        ReflectionTestUtils.setField(approvalService, "claimServiceUrl", "http://localhost:8082");
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("Success"));

        String result = approvalService.approveClaim(1L, "test-token");
        assertEquals("Claim approved successfully", result);
    }

    @Test
    public void testRejectClaim() {
        ReflectionTestUtils.setField(approvalService, "claimServiceUrl", "http://localhost:8082");
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("Success"));

        String result = approvalService.rejectClaim(1L, "test-token");
        assertEquals("Claim rejected successfully", result);
    }
}
