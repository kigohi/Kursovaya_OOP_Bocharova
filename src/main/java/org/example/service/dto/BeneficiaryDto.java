package org.example.service.dto;

import java.util.List;

public record BeneficiaryDto(
        String beneficiaryId,
        String firstName,
        String lastName,
        String address,
        List<String> needs,
        String assignedVolunteerId
) {}
