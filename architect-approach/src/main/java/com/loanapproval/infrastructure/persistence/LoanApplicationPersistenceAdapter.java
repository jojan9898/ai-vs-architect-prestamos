package com.loanapproval.infrastructure.persistence;

import com.loanapproval.domain.LoanApplicationRepository;
import com.loanapproval.domain.model.Age;
import com.loanapproval.domain.model.ApplicantName;
import com.loanapproval.domain.model.CreditScore;
import com.loanapproval.domain.model.LoanAmount;
import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.MonthlyIncome;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter: implements the domain port with JPA. All mapping between the
 * {@link LoanApplicationEntity} persistence model and the {@link LoanApplication}
 * domain aggregate happens here, keeping persistence concerns out of the domain.
 */
@Repository
class LoanApplicationPersistenceAdapter implements LoanApplicationRepository {

    private final JpaLoanApplicationRepository jpaRepository;

    LoanApplicationPersistenceAdapter(JpaLoanApplicationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public LoanApplication save(LoanApplication application) {
        LoanApplicationEntity entity = toEntity(application);
        LoanApplicationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<LoanApplication> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private LoanApplicationEntity toEntity(LoanApplication app) {
        return new LoanApplicationEntity(
            app.id(),
            app.applicantName().value(),
            app.age().value(),
            app.monthlyIncome().value(),
            app.loanAmount().value(),
            app.creditScore().value(),
            app.createdAt(),
            app.decision(),
            app.rejectionReasons()
        );
    }

    private LoanApplication toDomain(LoanApplicationEntity e) {
        return LoanApplication.reconstitute(
            e.getId(),
            new ApplicantName(e.getApplicantName()),
            new Age(e.getAge()),
            new MonthlyIncome(e.getMonthlyIncome()),
            new LoanAmount(e.getLoanAmount()),
            new CreditScore(e.getCreditScore()),
            e.getCreatedAt(),
            e.getDecision(),
            e.getRejectionReasons()
        );
    }
}
