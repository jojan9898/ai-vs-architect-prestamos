package com.loans.domain;

public enum RejectionReason {
    UNDERAGE("Applicant must be at least 18 years old"),
    INCOME_TOO_LOW("Monthly income must be at least 1000"),
    AMOUNT_TOO_HIGH("Requested amount cannot exceed 10 times the monthly income"),
    CREDIT_SCORE_TOO_LOW("Credit score must be at least 600");

    private final String message;

    RejectionReason(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
