package com.loanapproval.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link LoanApplicationEntity}. Used only by the
 * persistence adapter; the domain never sees this interface.
 */
public interface JpaLoanApplicationRepository extends JpaRepository<LoanApplicationEntity, UUID> {
}
