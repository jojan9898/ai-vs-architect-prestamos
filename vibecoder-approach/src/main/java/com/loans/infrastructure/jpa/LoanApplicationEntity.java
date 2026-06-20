package com.loans.infrastructure.jpa;

import com.loans.domain.Decision;
import com.loans.domain.RejectionReason;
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

@Entity
@Table(name = "loan_applications")
class LoanApplicationEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String applicantName;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal requestedAmount;

    @Column(nullable = false)
    private int creditScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Decision decision;

    @Convert(converter = RejectionReasonsConverter.class)
    @Column(columnDefinition = "text")
    private List<RejectionReason> rejectionReasons;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected LoanApplicationEntity() {}

    UUID getId() { return id; }
    void setId(UUID id) { this.id = id; }
    String getApplicantName() { return applicantName; }
    void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    int getAge() { return age; }
    void setAge(int age) { this.age = age; }
    BigDecimal getMonthlyIncome() { return monthlyIncome; }
    void setMonthlyIncome(BigDecimal monthlyIncome) { this.monthlyIncome = monthlyIncome; }
    BigDecimal getRequestedAmount() { return requestedAmount; }
    void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }
    int getCreditScore() { return creditScore; }
    void setCreditScore(int creditScore) { this.creditScore = creditScore; }
    Decision getDecision() { return decision; }
    void setDecision(Decision decision) { this.decision = decision; }
    List<RejectionReason> getRejectionReasons() { return rejectionReasons; }
    void setRejectionReasons(List<RejectionReason> rejectionReasons) { this.rejectionReasons = rejectionReasons; }
    Instant getCreatedAt() { return createdAt; }
    void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
