package com.loans.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValueObjectsTest {

    @Test
    void applicant_name_blank_is_rejected() {
        assertThatThrownBy(() -> new ApplicantName(""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ApplicantName("  "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ApplicantName(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void age_zero_or_negative_is_rejected() {
        assertThatThrownBy(() -> new Age(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Age(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void age_over_150_is_rejected() {
        assertThatThrownBy(() -> new Age(151)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void monthly_income_zero_or_negative_is_rejected() {
        assertThatThrownBy(() -> new MonthlyIncome(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MonthlyIncome(BigDecimal.valueOf(-1))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MonthlyIncome(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requested_amount_zero_or_negative_is_rejected() {
        assertThatThrownBy(() -> new RequestedAmount(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new RequestedAmount(BigDecimal.valueOf(-1))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void credit_score_negative_is_rejected() {
        assertThatThrownBy(() -> new CreditScore(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void credit_score_zero_is_valid() {
        assertThat(new CreditScore(0).value()).isEqualTo(0);
    }

    @Test
    void value_objects_equal_by_value() {
        assertThat(new Age(25)).isEqualTo(new Age(25));
        assertThat(new MonthlyIncome(BigDecimal.valueOf(1000)))
                .isEqualTo(new MonthlyIncome(BigDecimal.valueOf(1000)));
    }
}
