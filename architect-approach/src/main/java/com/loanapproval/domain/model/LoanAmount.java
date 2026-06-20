package com.loanapproval.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object: requested loan amount. Invariant: must be a positive amount of money.
 * The ratio rule (<= 10x income) is a policy rule evaluated against the application.
 */
public record LoanAmount(BigDecimal value) {

    public LoanAmount {
        Objects.requireNonNull(value, "loan amount must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("loan amount must be positive");
        }
    }
}
