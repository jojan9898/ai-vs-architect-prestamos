package com.loans.infrastructure.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.loans.application.EvaluateLoanUseCase;
import com.loans.application.dto.LoanRequest;
import com.loans.application.dto.LoanResponse;
import com.loans.domain.Decision;
import com.loans.infrastructure.exceptionhandler.GlobalExceptionHandler;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LoanController.class)
@Import(GlobalExceptionHandler.class)
class LoanControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    EvaluateLoanUseCase useCase;

    @Test
    void valid_approved_request_returns_201_with_decision() throws Exception {
        when(useCase.execute(any(LoanRequest.class)))
                .thenReturn(new LoanResponse(
                        UUID.randomUUID(), "Jane Doe", 25,
                        BigDecimal.valueOf(5000), BigDecimal.valueOf(20000), 750,
                        Decision.APPROVED, List.of(), Instant.parse("2026-01-01T00:00:00Z")));

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "applicantName": "Jane Doe",
                                  "age": 25,
                                  "monthlyIncome": 5000,
                                  "requestedAmount": 20000,
                                  "creditScore": 750
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("APPROVED"))
                .andExpect(jsonPath("$.rejectionReasons").isArray())
                .andExpect(jsonPath("$.rejectionReasons").isEmpty());
    }

    @Test
    void rejected_request_returns_201_with_reasons() throws Exception {
        when(useCase.execute(any(LoanRequest.class)))
                .thenReturn(new LoanResponse(
                        UUID.randomUUID(), "Jane Doe", 17,
                        BigDecimal.valueOf(500), BigDecimal.valueOf(20000), 500,
                        Decision.REJECTED,
                        List.of("Applicant must be at least 18 years old"),
                        Instant.parse("2026-01-01T00:00:00Z")));

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "applicantName": "Jane Doe",
                                  "age": 17,
                                  "monthlyIncome": 500,
                                  "requestedAmount": 20000,
                                  "creditScore": 500
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReasons[0]")
                        .value("Applicant must be at least 18 years old"));
    }

    @Test
    void missing_required_field_returns_400() throws Exception {
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "age": 25,
                                  "monthlyIncome": 5000,
                                  "requestedAmount": 20000,
                                  "creditScore": 750
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negative_age_returns_400() throws Exception {
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "applicantName": "Jane Doe",
                                  "age": -5,
                                  "monthlyIncome": 5000,
                                  "requestedAmount": 20000,
                                  "creditScore": 750
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
