package com.loanapproval.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Value Object: the outcome of evaluating an application.
 * Immutable; an APPROVED decision carries no reasons, a REJECTED one always carries
 * at least one reason. The list is copied defensively.
 */
public record Decision(ApplicationDecision status, List<RejectionReason> reasons) {

    public Decision {
        Objects.requireNonNull(status, "status must not be null");
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
        if (status == ApplicationDecision.APPROVED && !reasons.isEmpty()) {
            throw new IllegalArgumentException("an approved decision must have no rejection reasons");
        }
        if (status == ApplicationDecision.REJECTED && reasons.isEmpty()) {
            throw new IllegalArgumentException("a rejected decision must have at least one reason");
        }
    }

    public static Decision approved() {
        return new Decision(ApplicationDecision.APPROVED, List.of());
    }

    public static Decision rejected(List<RejectionReason> reasons) {
        return new Decision(ApplicationDecision.REJECTED, reasons);
    }

    public boolean isApproved() {
        return status == ApplicationDecision.APPROVED;
    }
}
