package com.loanapproval.interfaces.rest;

import com.loanapproval.application.dto.EvaluationResult;
import com.loanapproval.application.port.in.EvaluateLoanApplicationUseCase;
import com.loanapproval.domain.model.ApplicationDecision;
import com.loanapproval.domain.model.RejectionCode;
import com.loanapproval.domain.model.RejectionReason;
import com.loanapproval.interfaces.rest.dto.LoanApplicationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanApplicationController.class)
class LoanApplicationControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    EvaluateLoanApplicationUseCase useCase;

    @Test
    void valid_approved_request_returns_201_with_decision() throws Exception {
        when(useCase.evaluate(any())).thenReturn(new EvaluationResult(
            UUID.fromString("c0a80001-0000-0000-0000-000000000001"),
            ApplicationDecision.APPROVED,
            List.of()));

        LoanApplicationRequest req = new LoanApplicationRequest(
            "Jane Doe", 30, new BigDecimal("5000"), new BigDecimal("10000"), 700);

        mockMvc.perform(post("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.decision").value("APPROVED"))
            .andExpect(jsonPath("$.rejectionReasons").isArray())
            .andExpect(jsonPath("$.rejectionReasons").isEmpty());
    }

    @Test
    void rejected_request_returns_201_with_reasons_list() throws Exception {
        when(useCase.evaluate(any())).thenReturn(new EvaluationResult(
            UUID.fromString("c0a80001-0000-0000-0000-000000000002"),
            ApplicationDecision.REJECTED,
            List.of(new RejectionReason(RejectionCode.MINIMUM_AGE, "Applicant must be at least 18 years old"))));

        LoanApplicationRequest req = new LoanApplicationRequest(
            "Minor", 17, new BigDecimal("5000"), new BigDecimal("10000"), 700);

        mockMvc.perform(post("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.decision").value("REJECTED"))
            .andExpect(jsonPath("$.rejectionReasons[0].code").value("MINIMUM_AGE"))
            .andExpect(jsonPath("$.rejectionReasons[0].message").value("Applicant must be at least 18 years old"));
    }

    @Test
    void structurally_invalid_request_returns_400() throws Exception {
        LoanApplicationRequest req = new LoanApplicationRequest(
            "", -1, new BigDecimal("0"), new BigDecimal("0"), 200);

        mockMvc.perform(post("/api/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }
}
