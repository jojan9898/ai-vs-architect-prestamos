package com.loanapproval.domain.model;

import java.util.Objects;

/**
 * Value Object: a single rejection reason. Immutable and equal by value.
 */
public record RejectionReason(RejectionCode code, String message) {

    public RejectionReason {
        Objects.requireNonNull(code, "rejection code must not be null");
        Objects.requireNonNull(message, "rejection message must not be null");
        if (message.isBlank()) {
            throw new IllegalArgumentException("rejection message must not be blank");
        }
    }
}
