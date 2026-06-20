package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionCode;
import com.loanapproval.domain.model.RejectionReason;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Rule: requested amount must be <= maxMultiplier x monthly income (default 10x).
 */
public record LoanToIncomeRatioRule(int maxMultiplier) implements ApprovalRule {

    public LoanToIncomeRatioRule {
        if (maxMultiplier <= 0) {
            throw new IllegalArgumentException("maxMultiplier must be positive");
        }
    }

    @Override
    public Optional<RejectionReason> check(LoanApplication application) {
        BigDecimal limit = application.monthlyIncome().value()
            .multiply(BigDecimal.valueOf(maxMultiplier));
        if (application.loanAmount().value().compareTo(limit) > 0) {
            return Optional.of(new RejectionReason(RejectionCode.LOAN_TO_INCOME_RATIO,
                "Requested amount cannot exceed " + maxMultiplier + "x the monthly income"));
        }
        return Optional.empty();
    }
}
