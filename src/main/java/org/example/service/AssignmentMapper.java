package org.example.service;

import org.example.entity.AssignmentEntity;
import org.example.service.dto.AssignmentDto;

/** Маппер: переводит AssignmentEntity <-> AssignmentDto. */
public class AssignmentMapper {

    /** Entity -> DTO (в DTO кладём только id связанных сущностей). */
    public AssignmentDto toDto(AssignmentEntity e) {
        String volunteerId = e.getVolunteer() != null ? e.getVolunteer().getVolunteerId() : null;
        String taskId = e.getTask() != null ? e.getTask().getTaskId() : null;
        String eventId = e.getEvent() != null ? e.getEvent().getEventId() : null;

        return new AssignmentDto(
                e.getAssignmentId(),
                volunteerId,
                taskId,
                eventId,
                e.getAssignedDate(),
                e.getStatus()
        );
    }

    /** Применяет поля из DTO к Entity (ссылки volunteer/task/event выставляются в сервисе). */
    public void applyDto(AssignmentEntity e, AssignmentDto dto) {
        e.setAssignmentId(dto.assignmentId());
        e.setAssignedDate(dto.assignedDate());
        e.setStatus(dto.status());
    }
}
