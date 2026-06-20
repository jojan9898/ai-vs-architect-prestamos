package com.loanapproval.interfaces.rest.dto;

import com.loanapproval.domain.model.RejectionReason;

/**
 * One rejection reason in the response.
 */
public record RejectionReasonResponse(String code, String message) {

    public static RejectionReasonResponse from(RejectionReason reason) {
        return new RejectionReasonResponse(reason.code().name(), reason.message());
    }
}
