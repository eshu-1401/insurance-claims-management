
package com.claims.backend.dto;

import com.claims.backend.model.ClaimType;
import com.claims.backend.model.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClaimResponse(

        Long id,
        String claimantName,
        String officerName,
        String policyNumber,
        ClaimType claimType,
        ClaimStatus status,
        String description,
        LocalDate incidentDate,
        BigDecimal claimAmount,
        BigDecimal approvedAmount,
        String currency,
        String market,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
