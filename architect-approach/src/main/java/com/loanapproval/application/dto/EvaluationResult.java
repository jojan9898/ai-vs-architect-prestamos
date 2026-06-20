package com.loanapproval.application.dto;

import com.loanapproval.domain.model.ApplicationDecision;
import com.loanapproval.domain.model.RejectionReason;

import java.util.List;
import java.util.UUID;

/**
 * Application-level result returned to the web layer. Carries domain types but is
 * not a domain entity: it is an immutable projection of an evaluated application.
 */
public record EvaluationResult(UUID id, ApplicationDecision decision,
                               List<RejectionReason> rejectionReasons) {

    public EvaluationResult {
        rejectionReasons = rejectionReasons == null ? List.of() : List.copyOf(rejectionReasons);
    }
}
