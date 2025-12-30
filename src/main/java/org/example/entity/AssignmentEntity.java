package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Назначение волонтёра на задачу в рамках мероприятия. */
@Entity
@Table(name = "assignments")
public class AssignmentEntity {

    /** Уникальный идентификатор назначения. */
    @Id
    @Column(name = "assignment_id", length = 32)
    private String assignmentId;

    /** Волонтёр, участвующий в назначении (many-to-one). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private VolunteerEntity volunteer;

    /** Задача, на которую назначен волонтёр (many-to-one). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private TaskEntity task;

    /** Мероприятие, в рамках которого выполняется задача (many-to-one). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    /** Дата/время назначения (может задаваться автоматически в сервисе). */
    @Column(name = "assigned_date")
    private LocalDateTime assignedDate;

    /** Статус назначения (ASSIGNED/IN_PROGRESS/COMPLETED/CANCELLED). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AssignmentStatus status;

    public AssignmentEntity() {}

    public String getAssignmentId() { return assignmentId; }
    public void setAssignmentId(String assignmentId) { this.assignmentId = assignmentId; }

    public VolunteerEntity getVolunteer() { return volunteer; }
    public void setVolunteer(VolunteerEntity volunteer) { this.volunteer = volunteer; }

    public TaskEntity getTask() { return task; }
    public void setTask(TaskEntity task) { this.task = task; }

    public EventEntity getEvent() { return event; }
    public void setEvent(EventEntity event) { this.event = event; }

    public LocalDateTime getAssignedDate() { return assignedDate; }
    public void setAssignedDate(LocalDateTime assignedDate) { this.assignedDate = assignedDate; }

    public AssignmentStatus getStatus() { return status; }
    public void setStatus(AssignmentStatus status) { this.status = status; }
}
