package com.loanapproval.interfaces.rest.dto;

import com.loanapproval.application.dto.EvaluationResult;

import java.util.List;

/**
 * Response DTO: the evaluated application with its decision and, when rejected,
 * the full list of rejection reasons.
 */
public record LoanApplicationResponse(String id, String decision,
                                      List<RejectionReasonResponse> rejectionReasons) {

    public static LoanApplicationResponse from(EvaluationResult result) {
        List<RejectionReasonResponse> reasons = result.rejectionReasons().stream()
            .map(RejectionReasonResponse::from)
            .toList();
        return new LoanApplicationResponse(
            result.id().toString(),
            result.decision().name(),
            reasons
        );
    }
}
