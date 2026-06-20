package com.loanapproval.application.port.in;

import com.loanapproval.application.command.EvaluateLoanApplicationCommand;
import com.loanapproval.application.dto.EvaluationResult;

/**
 * Input port: the contract the web layer depends on. The web layer never reaches
 * the domain or the repository directly.
 */
public interface EvaluateLoanApplicationUseCase {

    EvaluationResult evaluate(EvaluateLoanApplicationCommand command);
}
