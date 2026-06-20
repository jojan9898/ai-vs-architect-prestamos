package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.Decision;
import com.loanapproval.domain.model.LoanApplication;

/**
 * Policy abstraction. A loan approval policy encapsulates the full set of approval
 * rules as a single strategy that produces a {@link Decision} for an application.
 * The aggregate root depends on this abstraction, not on any concrete rule set,
 * so the wiring of rules lives in the infrastructure config.
 */
public interface LoanApprovalPolicy {

    Decision evaluate(LoanApplication application);
}
