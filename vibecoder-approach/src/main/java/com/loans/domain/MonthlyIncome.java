package com.loans.domain;

import java.math.BigDecimal;

public record MonthlyIncome(BigDecimal value) {
    public MonthlyIncome {
        if (value == null || value.signum() <= 0)
            throw new IllegalArgumentException("Monthly income must be positive");
    }
}
