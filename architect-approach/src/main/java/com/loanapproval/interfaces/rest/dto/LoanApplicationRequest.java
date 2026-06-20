package com.loanapproval.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Inbound request DTO. Carries only structural validation (types, presence,
 * basic bounds). Domain invariants are enforced by the value objects, and the
 * approval thresholds are enforced by the policy. Each layer validates a
 * different concern.
 */
public record LoanApplicationRequest(
    @NotBlank String applicantName,
    @NotNull @Min(0) Integer age,
    @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal monthlyIncome,
    @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal loanAmount,
    @NotNull @Min(300) @Max(850) Integer creditScore
) {
}
