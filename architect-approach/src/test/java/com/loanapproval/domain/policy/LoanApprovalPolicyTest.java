package com.loanapproval.domain.policy;

import com.loanapproval.domain.model.ApplicationDecision;
import com.loanapproval.domain.model.ApplicantName;
import com.loanapproval.domain.model.Age;
import com.loanapproval.domain.model.CreditScore;
import com.loanapproval.domain.model.Decision;
import com.loanapproval.domain.model.LoanAmount;
import com.loanapproval.domain.model.LoanApplication;
import com.loanapproval.domain.model.MonthlyIncome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LoanApprovalPolicyTest {

    private static LoanApplication app(int age, String income, String amount, int score) {
        return LoanApplication.create(
            new ApplicantName("Test Applicant"),
            new Age(age),
            new MonthlyIncome(new BigDecimal(income)),
            new LoanAmount(new BigDecimal(amount)),
            new CreditScore(score),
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
    void minimum_age_rule_fails_below_threshold_and_passes_at_it() {
        var rule = new MinimumAgeRule(18);
        assertThat(rule.check(app(17, "5000", "1000", 700))).isPresent();
        assertThat(rule.check(app(18, "5000", "1000", 700))).isEmpty();
    }

    @Test
    void minimum_income_rule_fails_below_threshold_and_passes_at_it() {
        var rule = new MinimumIncomeRule(new BigDecimal("1000"));
        assertThat(rule.check(app(30, "999", "1000", 700))).isPresent();
        assertThat(rule.check(app(30, "1000", "1000", 700))).isEmpty();
    }

    @Test
    void loan_to_income_ratio_fails_above_limit_and_passes_at_it() {
        var rule = new LoanToIncomeRatioRule(10);
        assertThat(rule.check(app(30, "1000", "10001", 700))).isPresent();
        assertThat(rule.check(app(30, "1000", "10000", 700))).isEmpty();
    }

    @Test
    void minimum_credit_score_rule_fails_below_threshold_and_passes_at_it() {
        var rule = new MinimumCreditScoreRule(600);
        assertThat(rule.check(app(30, "5000", "1000", 599))).isPresent();
        assertThat(rule.check(app(30, "5000", "1000", 600))).isEmpty();
    }

    @Test
    void policy_approves_when_every_rule_passes() {
        Decision decision = defaultPolicy().evaluate(app(30, "5000", "10000", 700));
        assertThat(decision.isApproved()).isTrue();
        assertThat(decision.reasons()).isEmpty();
    }

    @Test
    void policy_reports_every_failed_rule_in_one_decision() {
        Decision decision = defaultPolicy().evaluate(app(17, "500", "20000", 550));

        assertThat(decision.status()).isEqualTo(ApplicationDecision.REJECTED);
        assertThat(decision.reasons()).hasSize(4);
    }
}
