package com.loans.domain;

public record ApplicantName(String value) {
    public ApplicantName {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Applicant name must not be blank");
    }
}
