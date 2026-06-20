package com.loanapproval.interfaces.rest;

import com.loanapproval.application.command.EvaluateLoanApplicationCommand;
import com.loanapproval.application.dto.EvaluationResult;
import com.loanapproval.application.port.in.EvaluateLoanApplicationUseCase;
import com.loanapproval.interfaces.rest.dto.LoanApplicationRequest;
import com.loanapproval.interfaces.rest.dto.LoanApplicationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin controller: parse HTTP, call the use case, map the result.
 * Zero business rules live here.
 */
@RestController
@RequestMapping("/api/loan-applications")
public class LoanApplicationController {

    private final EvaluateLoanApplicationUseCase useCase;

    public LoanApplicationController(EvaluateLoanApplicationUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<LoanApplicationResponse> evaluate(@Valid @RequestBody LoanApplicationRequest request) {
        EvaluateLoanApplicationCommand command = new EvaluateLoanApplicationCommand(
            request.applicantName(),
            request.age(),
            request.monthlyIncome(),
            request.loanAmount(),
            request.creditScore()
        );
        EvaluationResult result = useCase.evaluate(command);
        // The application is created and persisted either way; the decision in the
        // body tells whether it was APPROVED or REJECTED.
        return ResponseEntity.status(201).body(LoanApplicationResponse.from(result));
    }
}
