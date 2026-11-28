
package com.claims.backend.controller;

import com.claims.backend.dto.*;
import com.claims.backend.service.ClaimWorkflowService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimTrackingController {

    private final ClaimWorkflowService workflowService;

    private static final String DEMO_CLAIMANT =
            "customer@example.com";

    public ClaimTrackingController(
            ClaimWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @PatchMapping("/{id}/provide-info")
    public ClaimResponse provideInformation(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request) {

        return workflowService.provideInformation(
                id, DEMO_CLAIMANT, request);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getHistory(
            @PathVariable Long id) {

        return workflowService.getHistory(
                id, DEMO_CLAIMANT);
    }
}
