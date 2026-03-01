package com.insurance.claim;

import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.repository.ClaimRepository;
import com.insurance.claim.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private ClaimService claimService;

    @Test
    public void testSubmitClaim() {
        ClaimRequest request = new ClaimRequest("POL123", 5000.0, "Accident");
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setPolicyNumber("POL123");
        claim.setAmount(5000.0);
        claim.setReason("Accident");
        claim.setStatus("PENDING");
        claim.setUsername("testuser");

        when(claimRepository.save(any(Claim.class))).thenReturn(claim);

        Claim result = claimService.submitClaim(request, "testuser");

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertEquals("testuser", result.getUsername());
    }

    @Test
    public void testUpdateClaimStatus() {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setPolicyNumber("POL123");
        claim.setAmount(5000.0);
        claim.setReason("Accident");
        claim.setStatus("PENDING");
        claim.setUsername("testuser");
        
        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(claimRepository.save(any(Claim.class))).thenReturn(claim);

        Claim result = claimService.updateClaimStatus(1L, "APPROVED");

        assertEquals("APPROVED", result.getStatus());
    }
}
