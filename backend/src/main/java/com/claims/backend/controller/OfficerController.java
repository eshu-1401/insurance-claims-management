
package com.claims.backend.controller;

import com.claims.backend.dto.*;
import com.claims.backend.service.ClaimWorkflowService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/officer/claims")
public class OfficerController {

    private final ClaimWorkflowService workflowService;

    public OfficerController(
            ClaimWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @GetMapping
    public List<ClaimResponse> getAllClaims(
            Principal principal) {

        return workflowService.getAllClaims(
                principal.getName());
    }

    @PatchMapping("/{id}/assign")
    public ClaimResponse assignClaim(
            @PathVariable Long id,
            Principal principal) {

        return workflowService.assignClaim(
                id, principal.getName());
    }

    @PatchMapping("/{id}/request-info")
    public ClaimResponse requestInformation(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request,
            Principal principal) {

        return workflowService.requestInformation(
                id, principal.getName(), request);
    }

    @PatchMapping("/{id}/approve")
    public ClaimResponse approveClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request,
            Principal principal) {

        return workflowService.approveClaim(
                id, principal.getName(), request);
    }

    @PatchMapping("/{id}/reject")
    public ClaimResponse rejectClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request,
            Principal principal) {

        return workflowService.rejectClaim(
                id, principal.getName(), request);
    }

    @PatchMapping("/{id}/settle")
    public ClaimResponse settleClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request,
            Principal principal) {

        return workflowService.settleClaim(
                id, principal.getName(), request);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getHistory(
            @PathVariable Long id,
            Principal principal) {

        return workflowService.getHistory(
                id, principal.getName());
    }
}
