package com.loans.application;

import com.loans.application.dto.LoanRequest;
import com.loans.application.dto.LoanResponse;
import com.loans.domain.Age;
import com.loans.domain.ApplicantName;
import com.loans.domain.CreditScore;
import com.loans.domain.LoanApplication;
import com.loans.domain.LoanApplicationRepository;
import com.loans.domain.MonthlyIncome;
import com.loans.domain.RequestedAmount;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluateLoanUseCase {

    private final LoanApplicationRepository repository;
    private final Clock clock;

    public EvaluateLoanUseCase(LoanApplicationRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public LoanResponse execute(LoanRequest request) {
        LoanApplication application = LoanApplication.create(
                new ApplicantName(request.applicantName()),
                new Age(request.age()),
                new MonthlyIncome(request.monthlyIncome()),
                new RequestedAmount(request.requestedAmount()),
                new CreditScore(request.creditScore()),
                clock.instant());
        LoanApplication saved = repository.save(application);
        return LoanResponse.from(saved);
    }
}
