package com.loanapproval.domain;

import com.loanapproval.domain.model.LoanApplication;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port (repository) declared in the domain. The domain depends on this
 * abstraction; the JPA adapter that implements it lives in infrastructure.
 */
public interface LoanApplicationRepository {

    LoanApplication save(LoanApplication application);

    Optional<LoanApplication> findById(UUID id);
}
