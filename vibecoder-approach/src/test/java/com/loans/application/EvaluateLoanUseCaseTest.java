package com.loans.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loans.application.dto.LoanRequest;
import com.loans.application.dto.LoanResponse;
import com.loans.domain.Age;
import com.loans.domain.ApplicantName;
import com.loans.domain.CreditScore;
import com.loans.domain.Decision;
import com.loans.domain.LoanApplication;
import com.loans.domain.LoanApplicationRepository;
import com.loans.domain.MonthlyIncome;
import com.loans.domain.RequestedAmount;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluateLoanUseCaseTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    @Test
    void execute_approves_and_persists_when_all_rules_pass() {
        LoanApplicationRepository repo = mock(LoanApplicationRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        EvaluateLoanUseCase useCase = new EvaluateLoanUseCase(repo, FIXED_CLOCK);

        LoanResponse response = useCase.execute(new LoanRequest(
                "Jane Doe", 25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750));

        assertThat(response.decision()).isEqualTo(Decision.APPROVED);
        assertThat(response.rejectionReasons()).isEmpty();
        assertThat(response.createdAt()).isEqualTo(FIXED_NOW);
        verify(repo).save(any(LoanApplication.class));
    }

    @Test
    void execute_rejects_and_persists_when_rules_fail() {
        LoanApplicationRepository repo = mock(LoanApplicationRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        EvaluateLoanUseCase useCase = new EvaluateLoanUseCase(repo, FIXED_CLOCK);

        LoanResponse response = useCase.execute(new LoanRequest(
                "Jane Doe", 17, BigDecimal.valueOf(500), BigDecimal.valueOf(20000), 500));

        assertThat(response.decision()).isEqualTo(Decision.REJECTED);
        assertThat(response.rejectionReasons()).hasSize(4);
        verify(repo).save(any(LoanApplication.class));
    }

    @Test
    void execute_returns_response_with_persisted_data() {
        LoanApplicationRepository repo = mock(LoanApplicationRepository.class);
        UUID savedId = UUID.randomUUID();
        LoanApplication saved = new LoanApplication(
                savedId,
                new ApplicantName("Jane Doe"),
                new Age(25),
                new MonthlyIncome(BigDecimal.valueOf(5000)),
                new RequestedAmount(BigDecimal.valueOf(20000)),
                new CreditScore(750),
                Decision.APPROVED,
                List.of(),
                FIXED_NOW);
        when(repo.save(any())).thenReturn(saved);
        EvaluateLoanUseCase useCase = new EvaluateLoanUseCase(repo, FIXED_CLOCK);

        LoanResponse response = useCase.execute(new LoanRequest(
                "Jane Doe", 25, BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750));

        assertThat(response.id()).isEqualTo(savedId);
    }
}
