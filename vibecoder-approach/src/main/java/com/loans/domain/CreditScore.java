package com.loans.domain;

public record CreditScore(int value) {
    public CreditScore {
        if (value < 0)
            throw new IllegalArgumentException("Credit score must not be negative");
    }
}
