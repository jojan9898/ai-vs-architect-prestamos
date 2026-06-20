package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionCode;
import com.loanapproval.domain.model.RejectionReason;

import java.util.Optional;

/**
 * Rule: applicant age must be >= the configured minimum (default 18).
 * The threshold is injected so the rule is reusable and testable in isolation.
 */
public record MinimumAgeRule(int minimumAge) implements ApprovalRule {

    public MinimumAgeRule {
        if (minimumAge < 0) {
            throw new IllegalArgumentException("minimumAge must not be negative");
        }
    }

    @Override
    public Optional<RejectionReason> check(LoanApplication application) {
        if (application.age().value() < minimumAge) {
            return Optional.of(new RejectionReason(RejectionCode.MINIMUM_AGE,
                "Applicant must be at least " + minimumAge + " years old"));
        }
        return Optional.empty();
    }
}
