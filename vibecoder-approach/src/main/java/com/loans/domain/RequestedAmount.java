package com.loans.domain;

import java.math.BigDecimal;

public record RequestedAmount(BigDecimal value) {
    public RequestedAmount {
        if (value == null || value.signum() <= 0)
            throw new IllegalArgumentException("Requested amount must be positive");
    }
}
