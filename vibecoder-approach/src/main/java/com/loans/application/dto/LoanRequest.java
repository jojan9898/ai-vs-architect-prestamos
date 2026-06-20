package com.loans.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record LoanRequest(
        @NotBlank String applicantName,
        @NotNull @Positive Integer age,
        @NotNull @Positive BigDecimal monthlyIncome,
        @NotNull @Positive BigDecimal requestedAmount,
        @NotNull @Positive Integer creditScore
) {}
