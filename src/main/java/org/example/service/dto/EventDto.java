package org.example.service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record EventDto(
        String eventId,
        String name,
        LocalDateTime eventDate,
        String location,
        List<String> volunteerIds
) {}
