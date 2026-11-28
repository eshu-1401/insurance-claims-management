
package com.claims.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ClaimActionRequest(

        @NotBlank
        @Size(max = 2000)
        String remarks,

        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal approvedAmount

) {
}
