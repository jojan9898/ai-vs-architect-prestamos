package com.loanapproval.domain.model;

/**
 * Value Object: applicant age. The invariant here is "a valid age" (non-negative).
 * The approval threshold (>= 18) is a policy rule, NOT this value object's concern.
 */
public record Age(int value) {

    public Age {
        if (value < 0) {
            throw new IllegalArgumentException("age must not be negative");
        }
    }
}
