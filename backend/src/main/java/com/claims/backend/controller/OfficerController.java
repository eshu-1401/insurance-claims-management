
package com.claims.backend.controller;

import com.claims.backend.dto.*;
import com.claims.backend.service.ClaimWorkflowService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/officer/claims")
public class OfficerController {

    private final ClaimWorkflowService workflowService;

    private static final String DEMO_OFFICER =
            "officer@example.com";

    public OfficerController(
            ClaimWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @GetMapping
    public List<ClaimResponse> getAllClaims() {

        return workflowService.getAllClaims(DEMO_OFFICER);
    }

    @PatchMapping("/{id}/assign")
    public ClaimResponse assignClaim(
            @PathVariable Long id) {

        return workflowService.assignClaim(
                id, DEMO_OFFICER);
    }

    @PatchMapping("/{id}/request-info")
    public ClaimResponse requestInformation(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request) {

        return workflowService.requestInformation(
                id, DEMO_OFFICER, request);
    }

    @PatchMapping("/{id}/approve")
    public ClaimResponse approveClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request) {

        return workflowService.approveClaim(
                id, DEMO_OFFICER, request);
    }

    @PatchMapping("/{id}/reject")
    public ClaimResponse rejectClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request) {

        return workflowService.rejectClaim(
                id, DEMO_OFFICER, request);
    }

    @PatchMapping("/{id}/settle")
    public ClaimResponse settleClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request) {

        return workflowService.settleClaim(
                id, DEMO_OFFICER, request);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getHistory(
            @PathVariable Long id) {

        return workflowService.getHistory(
                id, DEMO_OFFICER);
    }
}
