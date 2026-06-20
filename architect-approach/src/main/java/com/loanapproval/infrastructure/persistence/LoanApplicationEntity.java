package com.loanapproval.infrastructure.persistence;

import com.loanapproval.domain.model.ApplicationDecision;
import com.loanapproval.domain.model.RejectionReason;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * JPA entity for a loan application. This is a persistence model, intentionally
 * separate from the domain aggregate: it flattens the value objects into columns
 * and stores the rejection reasons as JSON. The adapter maps between this and the
 * {@link com.loanapproval.domain.model.LoanApplication} aggregate.
 */
@Entity
@Table(name = "loan_applications")
public class LoanApplicationEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String applicantName;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal loanAmount;

    @Column(nullable = false)
    private int creditScore;

    @Column(nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private ApplicationDecision decision;

    @Convert(converter = RejectionReasonsConverter.class)
    @Column(columnDefinition = "text")
    private List<RejectionReason> rejectionReasons;

    protected LoanApplicationEntity() {
        // for JPA
    }

    public LoanApplicationEntity(UUID id, String applicantName, int age, BigDecimal monthlyIncome,
                                 BigDecimal loanAmount, int creditScore, Instant createdAt,
                                 ApplicationDecision decision, List<RejectionReason> rejectionReasons) {
        this.id = id;
        this.applicantName = applicantName;
        this.age = age;
        this.monthlyIncome = monthlyIncome;
        this.loanAmount = loanAmount;
        this.creditScore = creditScore;
        this.createdAt = createdAt;
        this.decision = decision;
        this.rejectionReasons = rejectionReasons;
    }

    public UUID getId() {
        return id;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public int getAge() {
        return age;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public ApplicationDecision getDecision() {
        return decision;
    }

    public List<RejectionReason> getRejectionReasons() {
        return rejectionReasons;
    }
}
