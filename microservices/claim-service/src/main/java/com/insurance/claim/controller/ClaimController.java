package com.insurance.claim.controller;

import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.security.JwtUtil;
import com.insurance.claim.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/claims")
@CrossOrigin(origins = "http://localhost:4200")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private JwtUtil jwtUtil;

    // ===================== SUBMIT CLAIM =====================
    @PostMapping("/submit")
    public ResponseEntity<?> submitClaim(
            @RequestBody ClaimRequest request,
            @RequestHeader("Authorization") String authHeader) {

        try {
            String token = authHeader.substring(7); // remove "Bearer "
            String username = jwtUtil.extractUsername(token);

            Claim claim = claimService.submitClaim(request, username);

            return ResponseEntity.ok(claim);
        } catch (RuntimeException e) {
            java.util.Map<String, String> error = new java.util.HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ===================== GET CLAIMS =====================
    @GetMapping("/all")
    public ResponseEntity<List<Claim>> getClaims(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        String role = jwtUtil.extractRole(token);

        System.out.println("Logged in user: " + username);
        System.out.println("Role: " + role);

        List<Claim> claims;

        if ("ROLE_OFFICER".equals(role)) {
            claims = claimService.getAllClaims();
        } else {
            claims = claimService.getClaimsByUsername(username);
        }

        return ResponseEntity.ok(claims);
    }

    // ===================== GET BY ID =====================
    @GetMapping("/{id}")
    public ResponseEntity<?> getClaimById(@PathVariable Long id) {
        Claim claim = claimService.getClaimById(id);
        return ResponseEntity.ok(claim);
    }

    // ===================== UPDATE STATUS =====================
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateClaimStatus(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request) {

        String status = request.get("status");
        Claim claim = claimService.updateClaimStatus(id, status);
        return ResponseEntity.ok(claim);
    }
}