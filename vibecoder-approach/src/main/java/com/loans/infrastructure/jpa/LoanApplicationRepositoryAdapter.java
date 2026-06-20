package com.loans.infrastructure.jpa;

import com.loans.domain.Age;
import com.loans.domain.ApplicantName;
import com.loans.domain.CreditScore;
import com.loans.domain.LoanApplication;
import com.loans.domain.LoanApplicationRepository;
import com.loans.domain.MonthlyIncome;
import com.loans.domain.RequestedAmount;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class LoanApplicationRepositoryAdapter implements LoanApplicationRepository {

    private final LoanJpaRepository jpaRepository;

    LoanApplicationRepositoryAdapter(LoanJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public LoanApplication save(LoanApplication application) {
        LoanApplicationEntity entity = toEntity(application);
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<LoanApplication> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private LoanApplicationEntity toEntity(LoanApplication app) {
        LoanApplicationEntity entity = new LoanApplicationEntity();
        entity.setId(app.getId());
        entity.setApplicantName(app.getApplicantName().value());
        entity.setAge(app.getAge().value());
        entity.setMonthlyIncome(app.getMonthlyIncome().value());
        entity.setRequestedAmount(app.getRequestedAmount().value());
        entity.setCreditScore(app.getCreditScore().value());
        entity.setDecision(app.getDecision());
        entity.setRejectionReasons(app.getRejectionReasons());
        entity.setCreatedAt(app.getCreatedAt());
        return entity;
    }

    private LoanApplication toDomain(LoanApplicationEntity entity) {
        return new LoanApplication(
                entity.getId(),
                new ApplicantName(entity.getApplicantName()),
                new Age(entity.getAge()),
                new MonthlyIncome(entity.getMonthlyIncome()),
                new RequestedAmount(entity.getRequestedAmount()),
                new CreditScore(entity.getCreditScore()),
                entity.getDecision(),
                entity.getRejectionReasons(),
                entity.getCreatedAt());
    }
}
