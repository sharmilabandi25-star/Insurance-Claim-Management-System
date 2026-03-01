package com.insurance.claim.service;


import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.repository.ClaimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ClaimService {

    @Autowired
    private ClaimRepository claimRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private static final String USER_SERVICE_URL = "http://localhost:8081/auth";

    public Claim submitClaim(ClaimRequest request, String username) {
        // Validate input fields
        if (request.getPolicyNumber() == null || request.getPolicyNumber().trim().isEmpty()) {
            throw new RuntimeException("Policy number is required");
        }
        
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }
        
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Reason is required");
        }
        
        // Check user balance
        try {
            Map<String, Object> balance = restTemplate.getForObject(
                USER_SERVICE_URL + "/balance/" + username, Map.class);
            
            Double remainingAmount = ((Number) balance.get("remainingAmount")).doubleValue();
            
            if (request.getAmount() > remainingAmount) {
                throw new RuntimeException("Insufficient balance. Remaining: ₹" + remainingAmount);
            }
        } catch (Exception e) {
            if (e.getMessage().contains("Insufficient balance")) {
                throw e;
            }
            System.err.println("Error checking balance: " + e.getMessage());
        }
        
        Claim claim = new Claim();
        claim.setPolicyNumber(request.getPolicyNumber());
        claim.setAmount(request.getAmount());
        claim.setReason(request.getReason());
        claim.setStatus("PENDING");
        claim.setUsername(username);
        return claimRepository.save(claim);
    }

    public List<Claim> getAllClaims() {
        try {
            List<Claim> claims = claimRepository.findAll();
            System.out.println("Repository returned " + claims.size() + " claims");
            return claims;
        } catch (Exception e) {
            System.err.println("Error in getAllClaims: " + e.getMessage());
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    public List<Claim> getClaimsByUsername(String username) {
        return claimRepository.findByUsername(username);
    }

    public Claim updateClaimStatus(Long id, String status) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        
        String oldStatus = claim.getStatus();
        claim.setStatus(status);
        Claim updatedClaim = claimRepository.save(claim);
        
        // Update user's used amount only when claim is approved
        if ("APPROVED".equals(status) && "PENDING".equals(oldStatus)) {
            try {
                Map<String, Object> updateRequest = Map.of(
                    "username", claim.getUsername(),
                    "amount", claim.getAmount()
                );
                restTemplate.postForObject(USER_SERVICE_URL + "/update-balance", updateRequest, Map.class);
                System.out.println("Updated balance for user: " + claim.getUsername() + ", amount: " + claim.getAmount());
            } catch (Exception e) {
                System.err.println("Error updating balance on approval: " + e.getMessage());
            }
        }
        
        return updatedClaim;
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
    }
}
