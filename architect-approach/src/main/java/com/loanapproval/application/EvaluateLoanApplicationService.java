package com.loanapproval.application;

import com.loanapproval.application.command.EvaluateLoanApplicationCommand;
import com.loanapproval.application.dto.EvaluationResult;
import com.loanapproval.application.port.in.EvaluateLoanApplicationUseCase;
import com.loanapproval.domain.LoanApplicationRepository;
import com.loanapproval.domain.model.Age;
import com.loanapproval.domain.model.ApplicantName;
import com.loanapproval.domain.model.CreditScore;
import com.loanapproval.domain.model.LoanAmount;
import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.MonthlyIncome;
import com.loanapproval.domain.policy.LoanApprovalPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/**
 * Use case: orchestrates evaluation of a loan application.
 *
 * It does NOT contain business rules. It builds the aggregate from the command,
 * asks the aggregate to evaluate itself against the policy (the rules live in the
 * domain), persists the result, and returns a projection. That is the whole job.
 */
@Service
public class EvaluateLoanApplicationService implements EvaluateLoanApplicationUseCase {

    private final LoanApplicationRepository repository;
    private final LoanApprovalPolicy approvalPolicy;
    private final Clock clock;

    public EvaluateLoanApplicationService(LoanApplicationRepository repository,
                                          LoanApprovalPolicy approvalPolicy, Clock clock) {
        this.repository = repository;
        this.approvalPolicy = approvalPolicy;
        this.clock = clock;
    }

    @Override
    @Transactional
    public EvaluationResult evaluate(EvaluateLoanApplicationCommand command) {
        LoanApplication application = LoanApplication.create(
            new ApplicantName(command.applicantName()),
            new Age(command.age()),
            new MonthlyIncome(command.monthlyIncome()),
            new LoanAmount(command.loanAmount()),
            new CreditScore(command.creditScore()),
            clock
        );
        // The aggregate owns the state change; the policy owns the rules.
        application.evaluate(approvalPolicy);
        LoanApplication saved = repository.save(application);
        return new EvaluationResult(saved.id(), saved.decision(), saved.rejectionReasons());
    }
}
