
package com.claims.backend.dto;

import com.claims.backend.model.ClaimStatus;
import java.time.LocalDateTime;

public record ClaimHistoryResponse(

        Long id,
        ClaimStatus oldStatus,
        ClaimStatus newStatus,
        String remarks,
        String changedBy,
        LocalDateTime changedAt

) {
}
