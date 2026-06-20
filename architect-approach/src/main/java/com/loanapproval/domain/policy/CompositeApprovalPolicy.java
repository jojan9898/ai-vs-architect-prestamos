package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.Decision;
import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionReason;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Policy implementation that composes a list of {@link ApprovalRule}s. It runs
 * every rule and collects all failures, so a rejection reports every reason at
 * once instead of stopping at the first one.
 */
public final class CompositeApprovalPolicy implements LoanApprovalPolicy {

    private final List<ApprovalRule> rules;

    public CompositeApprovalPolicy(List<ApprovalRule> rules) {
        this.rules = List.copyOf(Objects.requireNonNull(rules, "rules must not be null"));
    }

    @Override
    public Decision evaluate(LoanApplication application) {
        Objects.requireNonNull(application, "application must not be null");
        List<RejectionReason> reasons = rules.stream()
            .map(rule -> rule.check(application))
            .flatMap(Optional::stream)
            .toList();
        return reasons.isEmpty() ? Decision.approved() : Decision.rejected(reasons);
    }
}
