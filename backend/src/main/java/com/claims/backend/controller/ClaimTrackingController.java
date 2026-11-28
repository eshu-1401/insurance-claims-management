
package com.claims.backend.controller;

import com.claims.backend.dto.*;
import com.claims.backend.service.ClaimWorkflowService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimTrackingController {

    private final ClaimWorkflowService workflowService;

    public ClaimTrackingController(
            ClaimWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @PatchMapping("/{id}/provide-info")
    public ClaimResponse provideInformation(
            @PathVariable Long id,
            @Valid @RequestBody ClaimActionRequest request,
            Principal principal) {

        return workflowService.provideInformation(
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
