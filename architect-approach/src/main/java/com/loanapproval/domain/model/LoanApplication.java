package com.loanapproval.domain.model;

import com.loanapproval.domain.exception.ApplicationAlreadyEvaluatedException;
import com.loanapproval.domain.policy.LoanApprovalPolicy;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate Root.
 *
 * Owns the invariant: an application may be evaluated exactly once. The transition
 * to a decision (decision + rejection reasons set atomically) happens through the
 * behavior method {@link #evaluate(LoanApprovalPolicy)}; no external setter can
 * mutate the decision afterwards.
 *
 * Pure Java: no Spring, no JPA. Persistence concerns live in the infrastructure
 * adapter, which rebuilds the aggregate through {@link #reconstitute}.
 */
public final class LoanApplication {

    private final UUID id;
    private final ApplicantName applicantName;
    private final Age age;
    private final MonthlyIncome monthlyIncome;
    private final LoanAmount loanAmount;
    private final CreditScore creditScore;
    private final Instant createdAt;

    private ApplicationDecision decision;
    private List<RejectionReason> rejectionReasons;

    private LoanApplication(UUID id, ApplicantName applicantName, Age age, MonthlyIncome monthlyIncome,
                            LoanAmount loanAmount, CreditScore creditScore, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.applicantName = Objects.requireNonNull(applicantName, "applicantName must not be null");
        this.age = Objects.requireNonNull(age, "age must not be null");
        this.monthlyIncome = Objects.requireNonNull(monthlyIncome, "monthlyIncome must not be null");
        this.loanAmount = Objects.requireNonNull(loanAmount, "loanAmount must not be null");
        this.creditScore = Objects.requireNonNull(creditScore, "creditScore must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.decision = null;
        this.rejectionReasons = List.of();
    }

    /**
     * Factory for a brand-new, not-yet-evaluated application.
     */
    public static LoanApplication create(ApplicantName applicantName, Age age, MonthlyIncome monthlyIncome,
                                         LoanAmount loanAmount, CreditScore creditScore, Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        return new LoanApplication(UUID.randomUUID(), applicantName, age, monthlyIncome,
            loanAmount, creditScore, clock.instant());
    }

    /**
     * Factory used by the persistence adapter to rebuild a previously stored
     * aggregate (possibly already evaluated).
     */
    public static LoanApplication reconstitute(UUID id, ApplicantName applicantName, Age age,
                                               MonthlyIncome monthlyIncome, LoanAmount loanAmount,
                                               CreditScore creditScore, Instant createdAt,
                                               ApplicationDecision decision,
                                               List<RejectionReason> rejectionReasons) {
        LoanApplication app = new LoanApplication(id, applicantName, age, monthlyIncome,
            loanAmount, creditScore, createdAt);
        if (decision != null) {
            app.decision = decision;
            app.rejectionReasons = rejectionReasons == null ? List.of() : List.copyOf(rejectionReasons);
        }
        return app;
    }

    /**
     * Behavior: applies the approval policy exactly once and records the decision.
     * The policy (a strategy) holds the rules; the aggregate owns the state change.
     */
    public Decision evaluate(LoanApprovalPolicy policy) {
        Objects.requireNonNull(policy, "policy must not be null");
        if (this.decision != null) {
            throw new ApplicationAlreadyEvaluatedException(id);
        }
        Decision outcome = policy.evaluate(this);
        this.decision = outcome.status();
        this.rejectionReasons = outcome.reasons();
        return outcome;
    }

    public UUID id() {
        return id;
    }

    public ApplicantName applicantName() {
        return applicantName;
    }

    public Age age() {
        return age;
    }

    public MonthlyIncome monthlyIncome() {
        return monthlyIncome;
    }

    public LoanAmount loanAmount() {
        return loanAmount;
    }

    public CreditScore creditScore() {
        return creditScore;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public ApplicationDecision decision() {
        return decision;
    }

    public List<RejectionReason> rejectionReasons() {
        return rejectionReasons;
    }

    public boolean isEvaluated() {
        return decision != null;
    }
}
