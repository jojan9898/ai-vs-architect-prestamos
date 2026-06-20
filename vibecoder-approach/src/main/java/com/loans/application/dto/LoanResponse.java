package com.loans.application.dto;

import com.loans.domain.Decision;
import com.loans.domain.LoanApplication;
import com.loans.domain.RejectionReason;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        String applicantName,
        int age,
        BigDecimal monthlyIncome,
        BigDecimal requestedAmount,
        int creditScore,
        Decision decision,
        List<String> rejectionReasons,
        Instant createdAt
) {
    public static LoanResponse from(LoanApplication app) {
        return new LoanResponse(
                app.getId(),
                app.getApplicantName().value(),
                app.getAge().value(),
                app.getMonthlyIncome().value(),
                app.getRequestedAmount().value(),
                app.getCreditScore().value(),
                app.getDecision(),
                app.getRejectionReasons().stream().map(RejectionReason::message).toList(),
                app.getCreatedAt()
        );
    }
}
