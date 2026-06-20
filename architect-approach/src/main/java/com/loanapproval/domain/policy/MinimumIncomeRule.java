package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionCode;
import com.loanapproval.domain.model.RejectionReason;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Rule: monthly income must be >= the configured minimum (default 1000).
 */
public record MinimumIncomeRule(BigDecimal minimumIncome) implements ApprovalRule {

    public MinimumIncomeRule {
        if (minimumIncome == null || minimumIncome.signum() <= 0) {
            throw new IllegalArgumentException("minimumIncome must be positive");
        }
    }

    @Override
    public Optional<RejectionReason> check(LoanApplication application) {
        if (application.monthlyIncome().value().compareTo(minimumIncome) < 0) {
            return Optional.of(new RejectionReason(RejectionCode.MINIMUM_INCOME,
                "Monthly income must be at least " + minimumIncome.toPlainString()));
        }
        return Optional.empty();
    }
}
