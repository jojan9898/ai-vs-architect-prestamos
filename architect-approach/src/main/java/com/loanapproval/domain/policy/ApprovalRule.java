package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.RejectionReason;

import java.util.Optional;

/**
 * A single, atomic approval rule. Returns the rejection reason when the rule fails
 * for the given application, or empty when it passes. Rules are independent and
 * composable: the {@link CompositeApprovalPolicy} runs all of them and collects
 * every failure.
 */
public interface ApprovalRule {

    Optional<RejectionReason> check(LoanApplication application);
}
