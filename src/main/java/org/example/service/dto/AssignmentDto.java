package org.example.service.dto;

import org.example.entity.AssignmentStatus;

import java.time.LocalDateTime;

public record AssignmentDto(
        String assignmentId,
        String volunteerId,
        String taskId,
        String eventId,
        LocalDateTime assignedDate,
        AssignmentStatus status
) {}
