
//сущность задачи в бд
package org.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    @Column(name = "task_id", length = 32)
    private String taskId;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "duration_h")
    private int durationH;

    @Lob
    @Column(name = "required_skills")
    private String requiredSkills; // encoded

    // много задач -> один волонтёр (может быть null: задача не назначена)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id", nullable = true)
    private VolunteerEntity volunteer;

    public TaskEntity() {}

    // --- getters/setters ---

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDurationH() { return durationH; }
    public void setDurationH(int durationH) { this.durationH = durationH; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public VolunteerEntity getVolunteer() { return volunteer; }
    public void setVolunteer(VolunteerEntity volunteer) { this.volunteer = volunteer; }
}
