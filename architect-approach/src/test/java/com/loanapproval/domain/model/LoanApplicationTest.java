package com.loanapproval.domain.model;

import com.loanapproval.domain.exception.ApplicationAlreadyEvaluatedException;
import com.loanapproval.domain.policy.CompositeApprovalPolicy;
import com.loanapproval.domain.policy.LoanApprovalPolicy;
import com.loanapproval.domain.policy.LoanToIncomeRatioRule;
import com.loanapproval.domain.policy.MinimumAgeRule;
import com.loanapproval.domain.policy.MinimumCreditScoreRule;
import com.loanapproval.domain.policy.MinimumIncomeRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanApplicationTest {

    private static LoanApplication validApplication() {
        return LoanApplication.create(
            new ApplicantName("Jane Doe"),
            new Age(30),
            new MonthlyIncome(new BigDecimal("5000")),
            new LoanAmount(new BigDecimal("10000")),
            new CreditScore(700),
            Clock.systemUTC()
        );
    }

    private static LoanApprovalPolicy defaultPolicy() {
        return new CompositeApprovalPolicy(List.of(
            new MinimumAgeRule(18),
            new MinimumIncomeRule(new BigDecimal("1000")),
            new LoanToIncomeRatioRule(10),
            new MinimumCreditScoreRule(600)
        ));
    }

    @Test
    void new_application_is_not_yet_evaluated() {
        LoanApplication app = validApplication();
        assertThat(app.isEvaluated()).isFalse();
        assertThat(app.decision()).isNull();
        assertThat(app.rejectionReasons()).isEmpty();
    }

    @Test
    void evaluate_approves_a_valid_application() {
        LoanApplication app = validApplication();
        Decision decision = app.evaluate(defaultPolicy());

        assertThat(decision.status()).isEqualTo(ApplicationDecision.APPROVED);
        assertThat(decision.reasons()).isEmpty();
        assertThat(app.decision()).isEqualTo(ApplicationDecision.APPROVED);
        assertThat(app.isEvaluated()).isTrue();
    }

    @Test
    void evaluate_rejects_and_collects_every_reason() {
        LoanApplication app = LoanApplication.create(
            new ApplicantName("Minor Low Income Over Ask Bad Score"),
            new Age(17),
            new MonthlyIncome(new BigDecimal("500")),
            new LoanAmount(new BigDecimal("20000")),
            new CreditScore(550),
            Clock.systemUTC()
        );

        Decision decision = app.evaluate(defaultPolicy());

        assertThat(decision.status()).isEqualTo(ApplicationDecision.REJECTED);
        assertThat(decision.reasons()).hasSize(4);
        assertThat(decision.reasons())
            .extracting(RejectionReason::code)
            .containsExactlyInAnyOrder(
                RejectionCode.MINIMUM_AGE,
                RejectionCode.MINIMUM_INCOME,
                RejectionCode.LOAN_TO_INCOME_RATIO,
                RejectionCode.MINIMUM_CREDIT_SCORE);
    }

    @Test
    void an_application_cannot_be_evaluated_twice() {
        LoanApplication app = validApplication();
        app.evaluate(defaultPolicy());

        assertThatThrownBy(() -> app.evaluate(defaultPolicy()))
            .isInstanceOf(ApplicationAlreadyEvaluatedException.class);
    }
}
