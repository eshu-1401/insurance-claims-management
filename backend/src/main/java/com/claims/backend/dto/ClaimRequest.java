
package com.claims.backend.dto;

import com.claims.backend.model.ClaimType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimRequest(

        @NotBlank
        @Size(max = 100)
        String policyNumber,

        @NotNull
        ClaimType claimType,

        @NotBlank
        @Size(max = 2000)
        String description,

        @NotNull
        @PastOrPresent
        LocalDate incidentDate,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal claimAmount,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        @NotBlank
        @Size(max = 100)
        String market

) {
}
