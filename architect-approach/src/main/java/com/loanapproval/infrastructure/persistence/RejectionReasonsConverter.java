package com.loanapproval.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loanapproval.domain.model.RejectionReason;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

/**
 * Stores the list of rejection reasons as a JSON string in a single text column,
 * and rebuilds it on read. Uses a standalone ObjectMapper (the converter is
 * instantiated by JPA, not by Spring, so it cannot take a Spring-managed bean).
 */
@Converter
public class RejectionReasonsConverter implements AttributeConverter<List<RejectionReason>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<RejectionReason>> TYPE = new TypeReference<>() {};

    @Override
    public String convertToDatabaseColumn(List<RejectionReason> reasons) {
        if (reasons == null || reasons.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(reasons);
        } catch (Exception e) {
            throw new IllegalStateException("cannot serialize rejection reasons", e);
        }
    }

    @Override
    public List<RejectionReason> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return List.of();
        }
        try {
            return MAPPER.readValue(dbData, TYPE);
        } catch (Exception e) {
            throw new IllegalStateException("cannot deserialize rejection reasons", e);
        }
    }
}
