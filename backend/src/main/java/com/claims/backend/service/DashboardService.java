
package com.claims.backend.service;

import com.claims.backend.dto.DashboardResponse;
import com.claims.backend.model.*;
import com.claims.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DashboardService {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;

    public DashboardService(
            ClaimRepository claimRepository,
            UserRepository userRepository) {

        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (user.getRole() != Role.CLAIMS_OFFICER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }

        List<Claim> claims = claimRepository.findAll();

        Map<String, BigDecimal> outstandingLiability =
                new TreeMap<>();

        Map<String, BigDecimal> settledAmounts =
                new TreeMap<>();

        for (Claim claim : claims) {

            String currency = claim.getCurrency();

            outstandingLiability.putIfAbsent(
                    currency, BigDecimal.ZERO);

            settledAmounts.putIfAbsent(
                    currency, BigDecimal.ZERO);

            if (isOutstanding(claim)) {

                BigDecimal amount =
                        claim.getStatus() == ClaimStatus.APPROVED
                                ? claim.getApprovedAmount()
                                : claim.getClaimAmount();

                outstandingLiability.merge(
                        currency, amount, BigDecimal::add);
            }

            if (claim.getStatus() == ClaimStatus.SETTLED) {

                settledAmounts.merge(
                        currency,
                        claim.getApprovedAmount(),
                        BigDecimal::add);
            }
        }

        List<DashboardResponse.OfficerWorkload> workload =
                userRepository.findAll()
                        .stream()
                        .filter(officer ->
                                officer.getRole()
                                        == Role.CLAIMS_OFFICER)
                        .map(officer ->
                                calculateWorkload(officer, claims))
                        .toList();

        return new DashboardResponse(

                claims.size(),

                countByStatus(claims, ClaimStatus.SUBMITTED),

                countByStatus(claims, ClaimStatus.UNDER_REVIEW),

                countByStatus(claims, ClaimStatus.INFO_REQUIRED),

                countByStatus(claims, ClaimStatus.APPROVED),

                countByStatus(claims, ClaimStatus.REJECTED),

                countByStatus(claims, ClaimStatus.SETTLED),

                claims.stream()
                        .filter(this::isOutstanding)
                        .count(),

                claims.stream()
                        .filter(this::isOutstanding)
                        .filter(claim -> claim.getOfficer() == null)
                        .count(),

                outstandingLiability,

                settledAmounts,

                workload
        );
    }

    private long countByStatus(
            List<Claim> claims,
            ClaimStatus status) {

        return claims.stream()
                .filter(claim -> claim.getStatus() == status)
                .count();
    }

    private boolean isOutstanding(Claim claim) {

        return claim.getStatus() != ClaimStatus.SETTLED
                && claim.getStatus() != ClaimStatus.REJECTED;
    }

    private DashboardResponse.OfficerWorkload calculateWorkload(
            User officer, List<Claim> claims) {

        List<Claim> assignedClaims = claims.stream()
                .filter(claim -> claim.getOfficer() != null)
                .filter(claim ->
                        claim.getOfficer().getId()
                                .equals(officer.getId()))
                .toList();

        return new DashboardResponse.OfficerWorkload(

                officer.getId(),

                officer.getName(),

                assignedClaims.size(),

                assignedClaims.stream()
                        .filter(this::isOutstanding)
                        .count(),

                countByStatus(
                        assignedClaims, ClaimStatus.SETTLED),

                countByStatus(
                        assignedClaims, ClaimStatus.REJECTED)
        );
    }
}
