package com.insurance.approval.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class ApprovalService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${claim.service.url}")
    private String claimServiceUrl;

    public String approveClaim(Long claimId, String token) {
        String url = claimServiceUrl + "/claims/" + claimId + "/status";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);

        Map<String, String> body = new HashMap<>();
        body.put("status", "APPROVED");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    String.class
            );
            return "Claim approved successfully";
        } catch (Exception e) {
            throw new RuntimeException("Failed to approve claim: " + e.getMessage());
        }
    }

    public String rejectClaim(Long claimId, String token) {
        String url = claimServiceUrl + "/claims/" + claimId + "/status";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);

        Map<String, String> body = new HashMap<>();
        body.put("status", "REJECTED");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    String.class
            );
            return "Claim rejected successfully";
        } catch (Exception e) {
            throw new RuntimeException("Failed to reject claim: " + e.getMessage());
        }
    }
}
