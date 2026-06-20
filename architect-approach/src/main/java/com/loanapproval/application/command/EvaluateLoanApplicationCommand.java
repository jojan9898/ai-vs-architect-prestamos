package com.loanapproval.application.command;

import java.math.BigDecimal;

/**
 * Input command for the evaluate use case. Plain data; validation of structure
 * happens in the web DTO, validation of domain invariants happens in the
 * value objects. The use case only orchestrates.
 */
public record EvaluateLoanApplicationCommand(String applicantName, int age, BigDecimal monthlyIncome,
                                             BigDecimal loanAmount, int creditScore) {
}
