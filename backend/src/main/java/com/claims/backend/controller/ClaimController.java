
package com.claims.backend.controller;

import com.claims.backend.dto.ClaimRequest;
import com.claims.backend.dto.ClaimResponse;
import com.claims.backend.service.ClaimService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    // Temporary identity for local demonstration.
    // Replace with authenticated user in security phase.
    private static final String DEMO_CLAIMANT =
            "customer@example.com";

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(
            @Valid @RequestBody ClaimRequest request) {

        ClaimResponse response = claimService.submitClaim(
                request, DEMO_CLAIMANT);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ClaimResponse>> getMyClaims() {

        return ResponseEntity.ok(
                claimService.getMyClaims(DEMO_CLAIMANT));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                claimService.getClaimById(id, DEMO_CLAIMANT));
    }
}
