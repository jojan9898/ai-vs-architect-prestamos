package com.loans.infrastructure.jpa;

import com.loans.domain.RejectionReason;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Converter
class RejectionReasonsConverter implements AttributeConverter<List<RejectionReason>, String> {

    @Override
    public String convertToDatabaseColumn(List<RejectionReason> reasons) {
        if (reasons == null || reasons.isEmpty()) return "";
        return reasons.stream().map(Enum::name).collect(Collectors.joining(","));
    }

    @Override
    public List<RejectionReason> convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(RejectionReason::valueOf).toList();
    }
}
