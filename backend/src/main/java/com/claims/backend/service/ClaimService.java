
package com.claims.backend.service;

import com.claims.backend.dto.ClaimRequest;
import com.claims.backend.dto.ClaimResponse;
import com.claims.backend.model.*;
import com.claims.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Currency;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final ClaimHistoryRepository historyRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            UserRepository userRepository,
            ClaimHistoryRepository historyRepository) {

        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public ClaimResponse submitClaim(
            ClaimRequest request,
            String claimantEmail) {

        User claimant = userRepository
                .findByEmail(claimantEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claimant not found"));

        if (claimant.getRole() != Role.CLAIMANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only claimants can submit claims");
        }

        try {
            Currency.getInstance(request.currency());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid currency code");
        }

        Claim claim = new Claim();

        claim.setClaimant(claimant);
        claim.setPolicyNumber(request.policyNumber());
        claim.setClaimType(request.claimType());
        claim.setDescription(request.description());
        claim.setIncidentDate(request.incidentDate());
        claim.setClaimAmount(request.claimAmount());
        claim.setCurrency(request.currency());
        claim.setMarket(request.market());
        claim.setStatus(ClaimStatus.SUBMITTED);

        Claim savedClaim = claimRepository.save(claim);

        ClaimHistory history = new ClaimHistory();

        history.setClaim(savedClaim);
        history.setOldStatus(null);
        history.setNewStatus(ClaimStatus.SUBMITTED);
        history.setRemarks("Claim submitted by customer");
        history.setChangedBy(claimant);

        historyRepository.save(history);

        return mapToResponse(savedClaim);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> getMyClaims(
            String claimantEmail) {

        User claimant = userRepository
                .findByEmail(claimantEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claimant not found"));

        return claimRepository.findByClaimantId(claimant.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(
            Long id,
            String claimantEmail) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"));

        if (!claim.getClaimant().getEmail()
                .equalsIgnoreCase(claimantEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Claim not found");
        }

        return mapToResponse(claim);
    }

    private ClaimResponse mapToResponse(Claim claim) {

        return new ClaimResponse(
                claim.getId(),
                claim.getClaimant().getName(),

                claim.getOfficer() != null
                        ? claim.getOfficer().getName()
                        : null,

                claim.getPolicyNumber(),
                claim.getClaimType(),
                claim.getStatus(),
                claim.getDescription(),
                claim.getIncidentDate(),
                claim.getClaimAmount(),
                claim.getApprovedAmount(),
                claim.getCurrency(),
                claim.getMarket(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}
