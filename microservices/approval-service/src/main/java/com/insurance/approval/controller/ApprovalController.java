package com.insurance.approval.controller;

import com.insurance.approval.service.ApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/approve")
@CrossOrigin(origins = "http://localhost:4200")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @PutMapping("/{claimId}")
    @PreAuthorize("hasAuthority('ROLE_OFFICER')")
    public ResponseEntity<?> approveClaim(@PathVariable Long claimId, @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String message = approvalService.approveClaim(claimId, token);
            Map<String, String> response = new HashMap<>();
            response.put("message", message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{claimId}/reject")
    @PreAuthorize("hasAuthority('ROLE_OFFICER')")
    public ResponseEntity<?> rejectClaim(@PathVariable Long claimId, @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String message = approvalService.rejectClaim(claimId, token);
            Map<String, String> response = new HashMap<>();
            response.put("message", message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
