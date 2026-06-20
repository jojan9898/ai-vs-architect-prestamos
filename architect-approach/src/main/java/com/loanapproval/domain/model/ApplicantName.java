package com.loanapproval.domain.model;

import java.util.Objects;

/**
 * Value Object: applicant name. Immutable, self-validating, equal by value.
 */
public record ApplicantName(String value) {

    public ApplicantName {
        Objects.requireNonNull(value, "applicant name must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("applicant name must not be blank");
        }
        value = value.trim();
    }
}
