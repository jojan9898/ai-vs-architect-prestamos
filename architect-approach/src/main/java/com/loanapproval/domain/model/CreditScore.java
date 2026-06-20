package com.loanapproval.domain.model;

/**
 * Value Object: credit score. Invariant: must be a valid FICO-style score (300..850).
 * The approval threshold (>= 600) is a policy rule, separate from "is this a valid score".
 */
public record CreditScore(int value) {

    public static final int MIN = 300;
    public static final int MAX = 850;

    public CreditScore {
        if (value < MIN || value > MAX) {
            throw new IllegalArgumentException(
                "credit score must be between " + MIN + " and " + MAX);
        }
    }
}
