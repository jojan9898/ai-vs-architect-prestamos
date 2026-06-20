package com.loanapproval.domain.exception;

/**
 * Base class for domain exceptions. Thrown by the domain layer when a business
 * invariant is violated. Mapped to HTTP 422 by the web layer.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
