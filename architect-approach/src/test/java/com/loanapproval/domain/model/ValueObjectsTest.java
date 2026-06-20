package com.loanapproval.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValueObjectsTest {

    @Test
    void applicant_name_rejects_blank() {
        assertThatThrownBy(() -> new ApplicantName("   "))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void applicant_name_trims_value() {
        assertThat(new ApplicantName("  Jane Doe  ").value()).isEqualTo("Jane Doe");
    }

    @Test
    void age_rejects_negative() {
        assertThatThrownBy(() -> new Age(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void monthly_income_must_be_positive() {
        assertThatThrownBy(() -> new MonthlyIncome(BigDecimal.ZERO))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MonthlyIncome(new BigDecimal("-1")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loan_amount_must_be_positive() {
        assertThatThrownBy(() -> new LoanAmount(BigDecimal.ZERO))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void credit_score_must_be_within_valid_range() {
        assertThatThrownBy(() -> new CreditScore(299)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreditScore(851)).isInstanceOf(IllegalArgumentException.class);
        assertThat(new CreditScore(600).value()).isEqualTo(600);
    }

    @Test
    void approved_decision_cannot_carry_reasons() {
        assertThatThrownBy(() -> new Decision(ApplicationDecision.APPROVED,
            List.of(new RejectionReason(RejectionCode.MINIMUM_AGE, "x"))))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejected_decision_requires_at_least_one_reason() {
        assertThatThrownBy(() -> Decision.rejected(List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
