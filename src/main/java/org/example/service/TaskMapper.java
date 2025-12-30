package org.example.service;

import org.example.entity.TaskEntity;
import org.example.service.dto.TaskDto;
import org.example.util.ListCodec;

public class TaskMapper {
//конвертирование из энтити в дто
    //конвертор из моего объекта класса задач в таксдто
    public TaskDto toDto(TaskEntity e) {
        String volunteerId = (e.getVolunteer() != null) ? e.getVolunteer().getVolunteerId() : null;

        return new TaskDto(
                e.getTaskId(),
                e.getDescription(),
                e.getDurationH(),
                ListCodec.decode(e.getRequiredSkills()),
                volunteerId
        );
    }

    //применяет дто на энтити
    public void applyDto(TaskEntity e, TaskDto dto) {
        e.setTaskId(dto.taskId());
        e.setDescription(dto.description());
        e.setDurationH(dto.durationH());
        e.setRequiredSkills(ListCodec.encode(dto.requiredSkills()));
        // volunteer ставим отдельно (в сервисе), потому что там проверки “подходит/не подходит”
    }
}
