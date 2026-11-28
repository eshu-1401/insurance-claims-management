
package com.claims.backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(

        long totalClaims,
        long submittedClaims,
        long underReviewClaims,
        long informationRequiredClaims,
        long approvedClaims,
        long rejectedClaims,
        long settledClaims,
        long outstandingClaims,
        long unassignedClaims,

        Map<String, BigDecimal> outstandingLiability,
        Map<String, BigDecimal> settledAmounts,

        List<OfficerWorkload> officerWorkload

) {

    public record OfficerWorkload(
            Long officerId,
            String officerName,
            long totalAssigned,
            long activeClaims,
            long settledClaims,
            long rejectedClaims
    ) {
    }
}
