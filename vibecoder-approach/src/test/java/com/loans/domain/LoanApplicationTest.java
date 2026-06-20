package com.loans.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class LoanApplicationTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private LoanApplication createApplication(int age, BigDecimal income, BigDecimal amount, int creditScore) {
        return LoanApplication.create(
                new ApplicantName("Jane Doe"),
                new Age(age),
                new MonthlyIncome(income),
                new RequestedAmount(amount),
                new CreditScore(creditScore),
                NOW);
    }

    @Test
    void all_rules_pass_is_approved() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.APPROVED);
        assertThat(app.getRejectionReasons()).isEmpty();
    }

    @Test
    void underage_is_rejected_with_reason() {
        LoanApplication app = createApplication(17, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(app.getRejectionReasons()).containsExactly(RejectionReason.UNDERAGE);
    }

    @Test
    void income_below_1000_is_rejected_with_reason() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(999), BigDecimal.valueOf(2000), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(app.getRejectionReasons()).containsExactly(RejectionReason.INCOME_TOO_LOW);
    }

    @Test
    void amount_exceeding_10x_income_is_rejected_with_reason() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(1000), BigDecimal.valueOf(10001), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(app.getRejectionReasons()).containsExactly(RejectionReason.AMOUNT_TOO_HIGH);
    }

    @Test
    void amount_equal_to_10x_income_is_approved() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(1000), BigDecimal.valueOf(10000), 600);

        assertThat(app.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void credit_score_below_600_is_rejected_with_reason() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 599);

        assertThat(app.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(app.getRejectionReasons()).containsExactly(RejectionReason.CREDIT_SCORE_TOO_LOW);
    }

    @Test
    void credit_score_exactly_600_is_approved() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 600);

        assertThat(app.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void age_exactly_18_is_approved() {
        LoanApplication app = createApplication(18, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void income_exactly_1000_is_approved() {
        LoanApplication app = createApplication(25, BigDecimal.valueOf(1000), BigDecimal.valueOf(5000), 750);

        assertThat(app.getDecision()).isEqualTo(Decision.APPROVED);
    }

    @Test
    void multiple_violations_return_all_reasons() {
        LoanApplication app = createApplication(17, BigDecimal.valueOf(500), BigDecimal.valueOf(20000), 500);

        assertThat(app.getDecision()).isEqualTo(Decision.REJECTED);
        assertThat(app.getRejectionReasons()).containsExactly(
                RejectionReason.UNDERAGE,
                RejectionReason.INCOME_TOO_LOW,
                RejectionReason.AMOUNT_TOO_HIGH,
                RejectionReason.CREDIT_SCORE_TOO_LOW);
    }

    @Test
    void rejection_reasons_are_immutable() {
        LoanApplication app = createApplication(17, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);

        assertThatThrownBy(() -> app.getRejectionReasons().add(RejectionReason.INCOME_TOO_LOW))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void create_generates_unique_id() {
        LoanApplication app1 = createApplication(25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);
        LoanApplication app2 = createApplication(25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750);

        assertThat(app1.getId()).isNotEqualTo(app2.getId());
    }

    @Test
    void reconstruction_from_persistence_keeps_existing_decision() {
        LoanApplication reconstructed = new LoanApplication(
                java.util.UUID.randomUUID(),
                new ApplicantName("Jane Doe"),
                new Age(25),
                new MonthlyIncome(BigDecimal.valueOf(5000)),
                new RequestedAmount(BigDecimal.valueOf(20000)),
                new CreditScore(750),
                Decision.APPROVED,
                java.util.List.of(),
                NOW);

        assertThat(reconstructed.getDecision()).isEqualTo(Decision.APPROVED);
        assertThat(reconstructed.getRejectionReasons()).isEmpty();
    }
}
