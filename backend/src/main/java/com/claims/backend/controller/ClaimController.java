
package com.claims.backend.controller;

import com.claims.backend.dto.ClaimRequest;
import com.claims.backend.dto.ClaimResponse;
import com.claims.backend.service.ClaimService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(
            @Valid @RequestBody ClaimRequest request,
            Principal principal) {

        ClaimResponse response = claimService.submitClaim(
                request, principal.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ClaimResponse>> getMyClaims(
            Principal principal) {

        return ResponseEntity.ok(
                claimService.getMyClaims(
                        principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long id,
            Principal principal) {

        return ResponseEntity.ok(
                claimService.getClaimById(
                        id, principal.getName()));
    }
}
