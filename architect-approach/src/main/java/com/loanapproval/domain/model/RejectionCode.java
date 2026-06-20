package com.loanapproval.domain.model;

/**
 * Catalog of rejection reason codes. The human-readable message is built by each
 * policy rule using the actual threshold, so messages never go stale when a
 * threshold is reconfigured.
 */
public enum RejectionCode {
    MINIMUM_AGE,
    MINIMUM_INCOME,
    LOAN_TO_INCOME_RATIO,
    MINIMUM_CREDIT_SCORE
}
