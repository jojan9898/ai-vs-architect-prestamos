package com.loanapproval.application;

import com.loanapproval.application.command.EvaluateLoanApplicationCommand;
import com.loanapproval.application.dto.EvaluationResult;
import com.loanapproval.domain.LoanApplicationRepository;
import com.loanapproval.domain.model.ApplicationDecision;
import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.policy.CompositeApprovalPolicy;
import com.loanapproval.domain.policy.LoanApprovalPolicy;
import com.loanapproval.domain.policy.LoanToIncomeRatioRule;
import com.loanapproval.domain.policy.MinimumAgeRule;
import com.loanapproval.domain.policy.MinimumCreditScoreRule;
import com.loanapproval.domain.policy.MinimumIncomeRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EvaluateLoanApplicationServiceTest {

    @Mock
    LoanApplicationRepository repository;

    private final Clock clock = Clock.systemUTC();

    private LoanApprovalPolicy policy() {
        return new CompositeApprovalPolicy(List.of(
            new MinimumAgeRule(18),
            new MinimumIncomeRule(new BigDecimal("1000")),
            new LoanToIncomeRatioRule(10),
            new MinimumCreditScoreRule(600)
        ));
    }

    private EvaluateLoanApplicationService service() {
        return new EvaluateLoanApplicationService(repository, policy(), clock);
    }

    @Test
    void evaluates_and_persists_an_approved_application() {
        when(repository.save(any(LoanApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        EvaluationResult result = service().evaluate(new EvaluateLoanApplicationCommand(
            "Jane Doe", 30, new BigDecimal("5000"), new BigDecimal("10000"), 700));

        assertThat(result.id()).isNotNull();
        assertThat(result.decision()).isEqualTo(ApplicationDecision.APPROVED);
        assertThat(result.rejectionReasons()).isEmpty();
    }

    @Test
    void evaluates_and_persists_a_rejected_application_with_all_reasons() {
        when(repository.save(any(LoanApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        EvaluationResult result = service().evaluate(new EvaluateLoanApplicationCommand(
            "Minor", 17, new BigDecimal("500"), new BigDecimal("20000"), 550));

        assertThat(result.id()).isNotNull();
        assertThat(result.decision()).isEqualTo(ApplicationDecision.REJECTED);
        assertThat(result.rejectionReasons()).hasSize(4);
    }
}
