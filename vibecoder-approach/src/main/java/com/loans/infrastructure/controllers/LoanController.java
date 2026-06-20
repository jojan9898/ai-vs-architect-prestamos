package com.loans.infrastructure.controllers;

import com.loans.application.EvaluateLoanUseCase;
import com.loans.application.dto.LoanRequest;
import com.loans.application.dto.LoanResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final EvaluateLoanUseCase useCase;

    public LoanController(EvaluateLoanUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> submit(@Valid @RequestBody LoanRequest request) {
        LoanResponse response = useCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
