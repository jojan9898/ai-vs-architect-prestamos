package com.loanapproval.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object: monthly income. Invariant: must be a positive amount of money.
 * The approval threshold (>= 1000) is a policy rule.
 */
public record MonthlyIncome(BigDecimal value) {

    public MonthlyIncome {
        Objects.requireNonNull(value, "monthly income must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("monthly income must be positive");
        }
    }
}
