package org.example.service;

import org.example.entity.AssignmentEntity;
import org.example.entity.AssignmentStatus;
import org.example.entity.EventEntity;
import org.example.entity.TaskEntity;
import org.example.entity.VolunteerEntity;
import org.example.repository.AssignmentRepository;
import org.example.repository.EventRepository;
import org.example.repository.TaskRepository;
import org.example.repository.VolunteerRepository;
import org.example.service.dto.AssignmentDto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final VolunteerRepository volunteerRepository;
    private final TaskRepository taskRepository;
    private final EventRepository eventRepository;
    private final AssignmentMapper mapper = new AssignmentMapper();

    public AssignmentServiceImpl(
            AssignmentRepository assignmentRepository,
            VolunteerRepository volunteerRepository,
            TaskRepository taskRepository,
            EventRepository eventRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.volunteerRepository = volunteerRepository;
        this.taskRepository = taskRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public AssignmentDto create(AssignmentDto dto) {
        if (assignmentRepository.existsById(dto.assignmentId())) {
            throw new RuntimeException("Assignment already exists: " + dto.assignmentId());
        }

        AssignmentEntity e = new AssignmentEntity();
        mapper.applyDto(e, dto);
        applyRefs(e, dto.volunteerId(), dto.taskId(), dto.eventId());
        normalize(e);
        return mapper.toDto(assignmentRepository.save(e));
    }

    @Override
    public AssignmentDto get(String id) {
        AssignmentEntity e = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found: " + id));
        return mapper.toDto(e);
    }

    @Override
    public List<AssignmentDto> list() {
        Comparator<AssignmentEntity> cmp = Comparator.comparing(
                AssignmentEntity::getAssignmentId,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
        );
        return assignmentRepository.findAll().stream()
                .sorted(cmp)
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public AssignmentDto update(String id, AssignmentDto dto) {
        AssignmentEntity e = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found: " + id));

        AssignmentDto fixed = new AssignmentDto(
                id,
                dto.volunteerId(),
                dto.taskId(),
                dto.eventId(),
                dto.assignedDate(),
                dto.status()
        );

        mapper.applyDto(e, fixed);
        applyRefs(e, fixed.volunteerId(), fixed.taskId(), fixed.eventId());
        normalize(e);
        return mapper.toDto(assignmentRepository.save(e));
    }

    @Override
    public void delete(String id) {
        assignmentRepository.deleteById(id);
    }

    private void applyRefs(AssignmentEntity e, String volunteerId, String taskId, String eventId) {
        e.setVolunteer(requireVolunteer(volunteerId));
        e.setTask(requireTask(taskId));
        e.setEvent(requireEvent(eventId));
    }

    private VolunteerEntity requireVolunteer(String volunteerId) {
        if (volunteerId == null || volunteerId.isBlank()) {
            throw new RuntimeException("Volunteer id is required");
        }
        return volunteerRepository.findById(volunteerId)
                .orElseThrow(() -> new RuntimeException("Volunteer not found: " + volunteerId));
    }

    private TaskEntity requireTask(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            throw new RuntimeException("Task id is required");
        }
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
    }

    private EventEntity requireEvent(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new RuntimeException("Event id is required");
        }
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found: " + eventId));
    }

    private void normalize(AssignmentEntity e) {
        if (e.getAssignedDate() == null) {
            e.setAssignedDate(LocalDateTime.now());
        }
        if (e.getStatus() == null) {
            e.setStatus(AssignmentStatus.ASSIGNED);
        }
    }
}
