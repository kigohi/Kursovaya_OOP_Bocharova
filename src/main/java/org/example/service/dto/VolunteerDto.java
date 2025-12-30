package org.example.service.dto;

import org.example.entity.VolunteerType;

import java.util.List;

public record VolunteerDto(
        String volunteerId,
        String fullName,
        Integer age,
        String contactInfo,
        String experienceLevel,
        VolunteerType volunteerType,
        List<String> availableDays,

        // support
        List<String> languagesSpoken,
        List<String> targetGroups,

        // medical
        Boolean certification,
        String specialization,

        // delivery
        String vehicleType,
        Double maxWeight
) {}
