
package com.claims.backend.service;

import com.claims.backend.dto.*;
import com.claims.backend.model.*;
import com.claims.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional
public class ClaimWorkflowService {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final ClaimHistoryRepository historyRepository;

    public ClaimWorkflowService(
            ClaimRepository claimRepository,
            UserRepository userRepository,
            ClaimHistoryRepository historyRepository) {

        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    private Claim findClaim(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"));
    }

    private User findUser(String email, Role role) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (user.getRole() != role) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Operation not permitted");
        }

        return user;
    }

    private void requireStatus(
            Claim claim, ClaimStatus expected) {

        if (claim.getStatus() != expected) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Operation not allowed for status "
                            + claim.getStatus());
        }
    }

    private void requireAssignedOfficer(
            Claim claim, User officer) {

        if (claim.getOfficer() == null ||
                !claim.getOfficer().getId()
                        .equals(officer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Claim is not assigned to this officer");
        }
    }

    private void requireClaimOwner(
            Claim claim, User claimant) {

        if (!claim.getClaimant().getId()
                .equals(claimant.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Claim not found");
        }
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims(String email) {

        findUser(email, Role.CLAIMS_OFFICER);

        return claimRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ClaimResponse assignClaim(
            Long id, String email) {

        User officer = findUser(
                email, Role.CLAIMS_OFFICER);

        Claim claim = findClaim(id);

        requireStatus(claim, ClaimStatus.SUBMITTED);

        if (claim.getOfficer() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Claim already assigned");
        }

        claim.setOfficer(officer);

        return changeStatus(
                claim,
                ClaimStatus.UNDER_REVIEW,
                "Claim assigned to officer",
                officer);
    }

    public ClaimResponse requestInformation(
            Long id, String email,
            ClaimActionRequest request) {

        User officer = findUser(
                email, Role.CLAIMS_OFFICER);

        Claim claim = findClaim(id);

        requireAssignedOfficer(claim, officer);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);

        return changeStatus(
                claim,
                ClaimStatus.INFO_REQUIRED,
                request.remarks(),
                officer);
    }

    public ClaimResponse provideInformation(
            Long id, String email,
            ClaimActionRequest request) {

        User claimant = findUser(
                email, Role.CLAIMANT);

        Claim claim = findClaim(id);

        requireClaimOwner(claim, claimant);
        requireStatus(claim, ClaimStatus.INFO_REQUIRED);

        return changeStatus(
                claim,
                ClaimStatus.UNDER_REVIEW,
                request.remarks(),
                claimant);
    }

    public ClaimResponse approveClaim(
            Long id, String email,
            ClaimActionRequest request) {

        User officer = findUser(
                email, Role.CLAIMS_OFFICER);

        Claim claim = findClaim(id);

        requireAssignedOfficer(claim, officer);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);

        if (request.approvedAmount() == null ||
                request.approvedAmount().signum() <= 0 ||
                request.approvedAmount()
                        .compareTo(claim.getClaimAmount()) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Approved amount must be positive "
                            + "and cannot exceed claimed amount");
        }

        claim.setApprovedAmount(
                request.approvedAmount());

        return changeStatus(
                claim,
                ClaimStatus.APPROVED,
                request.remarks(),
                officer);
    }

    public ClaimResponse rejectClaim(
            Long id, String email,
            ClaimActionRequest request) {

        User officer = findUser(
                email, Role.CLAIMS_OFFICER);

        Claim claim = findClaim(id);

        requireAssignedOfficer(claim, officer);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);

        return changeStatus(
                claim,
                ClaimStatus.REJECTED,
                request.remarks(),
                officer);
    }

    public ClaimResponse settleClaim(
            Long id, String email,
            ClaimActionRequest request) {

        User officer = findUser(
                email, Role.CLAIMS_OFFICER);

        Claim claim = findClaim(id);

        requireAssignedOfficer(claim, officer);
        requireStatus(claim, ClaimStatus.APPROVED);

        return changeStatus(
                claim,
                ClaimStatus.SETTLED,
                request.remarks(),
                officer);
    }

    @Transactional(readOnly = true)
    public List<ClaimHistoryResponse> getHistory(
            Long id, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        Claim claim = findClaim(id);

        if (user.getRole() == Role.CLAIMANT) {
            requireClaimOwner(claim, user);
        } else if (user.getRole() != Role.CLAIMS_OFFICER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN);
        }

        return historyRepository
                .findByClaimIdOrderByChangedAtAsc(id)
                .stream()
                .map(history -> new ClaimHistoryResponse(
                        history.getId(),
                        history.getOldStatus(),
                        history.getNewStatus(),
                        history.getRemarks(),
                        history.getChangedBy().getName(),
                        history.getChangedAt()))
                .toList();
    }

    private ClaimResponse changeStatus(
            Claim claim,
            ClaimStatus newStatus,
            String remarks,
            User changedBy) {

        ClaimStatus oldStatus = claim.getStatus();

        claim.setStatus(newStatus);

        Claim saved = claimRepository.saveAndFlush(claim);

        ClaimHistory history = new ClaimHistory();

        history.setClaim(saved);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        history.setChangedBy(changedBy);

        historyRepository.save(history);

        return mapToResponse(saved);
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
