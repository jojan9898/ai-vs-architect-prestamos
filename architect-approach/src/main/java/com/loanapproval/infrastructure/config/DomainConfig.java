package com.loanapproval.infrastructure.config;

import com.loanapproval.domain.policy.ApprovalRule;
import com.loanapproval.domain.policy.CompositeApprovalPolicy;
import com.loanapproval.domain.policy.LoanApprovalPolicy;
import com.loanapproval.domain.policy.LoanToIncomeRatioRule;
import com.loanapproval.domain.policy.MinimumAgeRule;
import com.loanapproval.domain.policy.MinimumCreditScoreRule;
import com.loanapproval.domain.policy.MinimumIncomeRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

/**
 * Wires the domain policy and the clock as Spring beans.
 *
 * This is the single place where the approval thresholds (the business numbers)
 * are configured. The domain defines the rules; the infrastructure assembles them.
 * Change a threshold here and every rule message updates automatically.
 */
@Configuration
public class DomainConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public LoanApprovalPolicy loanApprovalPolicy() {
        List<ApprovalRule> rules = List.of(
            new MinimumAgeRule(18),
            new MinimumIncomeRule(new BigDecimal("1000")),
            new LoanToIncomeRatioRule(10),
            new MinimumCreditScoreRule(600)
        );
        return new CompositeApprovalPolicy(rules);
    }
}
