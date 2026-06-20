package com.loans.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoanApplication {

    static final int MIN_AGE = 18;
    static final BigDecimal MIN_INCOME = BigDecimal.valueOf(1000);
    static final int MAX_AMOUNT_MULTIPLIER = 10;
    static final int MIN_CREDIT_SCORE = 600;

    private final UUID id;
    private final ApplicantName applicantName;
    private final Age age;
    private final MonthlyIncome monthlyIncome;
    private final RequestedAmount requestedAmount;
    private final CreditScore creditScore;
    private final Decision decision;
    private final List<RejectionReason> rejectionReasons;
    private final Instant createdAt;

    public static LoanApplication create(
            ApplicantName applicantName,
            Age age,
            MonthlyIncome monthlyIncome,
            RequestedAmount requestedAmount,
            CreditScore creditScore,
            Instant now) {
        return new LoanApplication(
                UUID.randomUUID(),
                applicantName,
                age,
                monthlyIncome,
                requestedAmount,
                creditScore,
                null,
                List.of(),
                now);
    }

    public LoanApplication(
            UUID id,
            ApplicantName applicantName,
            Age age,
            MonthlyIncome monthlyIncome,
            RequestedAmount requestedAmount,
            CreditScore creditScore,
            Decision decision,
            List<RejectionReason> rejectionReasons,
            Instant createdAt) {
        this.id = id;
        this.applicantName = applicantName;
        this.age = age;
        this.monthlyIncome = monthlyIncome;
        this.requestedAmount = requestedAmount;
        this.creditScore = creditScore;
        this.createdAt = createdAt;
        if (decision == null) {
            EvaluationResult result = evaluate();
            this.decision = result.decision();
            this.rejectionReasons = result.reasons();
        } else {
            this.decision = decision;
            this.rejectionReasons = List.copyOf(rejectionReasons);
        }
    }

    private EvaluationResult evaluate() {
        List<RejectionReason> reasons = new ArrayList<>();

        if (age.value() < MIN_AGE)
            reasons.add(RejectionReason.UNDERAGE);
        if (monthlyIncome.value().compareTo(MIN_INCOME) < 0)
            reasons.add(RejectionReason.INCOME_TOO_LOW);
        if (requestedAmount.value().compareTo(monthlyIncome.value().multiply(BigDecimal.valueOf(MAX_AMOUNT_MULTIPLIER))) > 0)
            reasons.add(RejectionReason.AMOUNT_TOO_HIGH);
        if (creditScore.value() < MIN_CREDIT_SCORE)
            reasons.add(RejectionReason.CREDIT_SCORE_TOO_LOW);

        Decision decision = reasons.isEmpty() ? Decision.APPROVED : Decision.REJECTED;
        return new EvaluationResult(decision, List.copyOf(reasons));
    }

    private record EvaluationResult(Decision decision, List<RejectionReason> reasons) {}

    public UUID getId() { return id; }
    public ApplicantName getApplicantName() { return applicantName; }
    public Age getAge() { return age; }
    public MonthlyIncome getMonthlyIncome() { return monthlyIncome; }
    public RequestedAmount getRequestedAmount() { return requestedAmount; }
    public CreditScore getCreditScore() { return creditScore; }
    public Decision getDecision() { return decision; }
    public List<RejectionReason> getRejectionReasons() { return rejectionReasons; }
    public Instant getCreatedAt() { return createdAt; }
}
