package com.loanapproval.domain.exception;

import java.util.UUID;

/**
 * Thrown when an attempt is made to evaluate an already-decided application.
 * Protects the aggregate's "evaluate exactly once" invariant.
 */
public class ApplicationAlreadyEvaluatedException extends DomainException {

    public ApplicationAlreadyEvaluatedException(UUID id) {
        super("loan application " + id + " has already been evaluated");
    }
}
