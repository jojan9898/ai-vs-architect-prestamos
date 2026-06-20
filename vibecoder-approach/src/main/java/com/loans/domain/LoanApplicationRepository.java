package com.loans.domain;

import java.util.Optional;
import java.util.UUID;

public interface LoanApplicationRepository {
    LoanApplication save(LoanApplication application);
    Optional<LoanApplication> findById(UUID id);
}
