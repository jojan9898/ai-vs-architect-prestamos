package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionCode;
import com.loanapproval.domain.model.RejectionReason;

import java.util.Optional;

/**
 * Rule: credit score must be >= the configured minimum (default 600).
 */
public record MinimumCreditScoreRule(int minimumScore) implements ApprovalRule {

    public MinimumCreditScoreRule {
        if (minimumScore < 0) {
            throw new IllegalArgumentException("minimumScore must not be negative");
        }
    }

    @Override
    public Optional<RejectionReason> check(LoanApplication application) {
        if (application.creditScore().value() < minimumScore) {
            return Optional.of(new RejectionReason(RejectionCode.MINIMUM_CREDIT_SCORE,
                "Credit score must be at least " + minimumScore));
        }
        return Optional.empty();
    }
}
