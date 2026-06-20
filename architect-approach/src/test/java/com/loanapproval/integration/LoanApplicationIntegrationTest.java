package com.loanapproval.integration;

import com.loanapproval.application.command.EvaluateLoanApplicationCommand;
import com.loanapproval.application.dto.EvaluationResult;
import com.loanapproval.application.port.in.EvaluateLoanApplicationUseCase;
import com.loanapproval.domain.LoanApplicationRepository;
import com.loanapproval.domain.model.ApplicationDecision;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full-stack integration test: use case -> domain -> JPA adapter -> H2.
 * Verifies the decision is computed by the domain policy AND persisted, including
 * the JSON round-trip of the rejection reasons through the converter.
 */
@SpringBootTest
@ActiveProfiles("test")
class LoanApplicationIntegrationTest {

    @Autowired
    EvaluateLoanApplicationUseCase useCase;
    @Autowired
    LoanApplicationRepository repository;

    @Test
    void approved_application_is_persisted_with_its_decision() {
        EvaluationResult result = useCase.evaluate(new EvaluateLoanApplicationCommand(
            "Jane Doe", 30, new BigDecimal("5000"), new BigDecimal("10000"), 700));

        assertThat(result.decision()).isEqualTo(ApplicationDecision.APPROVED);
        assertThat(repository.findById(result.id())).isPresent()
            .hasValueSatisfying(app ->
                assertThat(app.decision()).isEqualTo(ApplicationDecision.APPROVED));
    }

    @Test
    void rejected_application_is_persisted_with_all_reasons() {
        EvaluationResult result = useCase.evaluate(new EvaluateLoanApplicationCommand(
            "Minor", 17, new BigDecimal("500"), new BigDecimal("20000"), 550));

        assertThat(result.decision()).isEqualTo(ApplicationDecision.REJECTED);
        assertThat(result.rejectionReasons()).hasSize(4);
        assertThat(repository.findById(result.id())).isPresent()
            .hasValueSatisfying(app -> {
                assertThat(app.decision()).isEqualTo(ApplicationDecision.REJECTED);
                // proves the JSON converter round-trips the reasons on read-back
                assertThat(app.rejectionReasons()).hasSize(4);
            });
    }
}
