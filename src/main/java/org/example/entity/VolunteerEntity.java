package org.example.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteers")
public class VolunteerEntity {

    @Id
    @Column(name = "volunteer_id", length = 32)
    private String volunteerId;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "age")
    private Integer age;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "experience_level")
    private String experienceLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "volunteer_type", nullable = false)
    private VolunteerType volunteerType;

    // Важно: таблиц всего две, поэтому списки держим “упакованными” в TEXT.
    @Lob
    @Column(name = "available_days")
    private String availableDays; // encoded

    @Lob
    @Column(name = "languages_spoken")
    private String languagesSpoken; // encoded (для SUPPORT)

    @Lob
    @Column(name = "target_groups")
    private String targetGroups; // encoded (для SUPPORT)

    @Column(name = "certification")
    private Integer certification; // 0/1 (для MEDICAL)

    @Column(name = "specialization")
    private String specialization; // (для MEDICAL)

    @Column(name = "vehicle_type")
    private String vehicleType; // (для DELIVERY)

    @Column(name = "max_weight")
    private Double maxWeight; // (для DELIVERY)

    // 1 волонтёр -> много задач
    @OneToMany(mappedBy = "volunteer", fetch = FetchType.LAZY)
    private List<TaskEntity> tasks = new ArrayList<>();

    public VolunteerEntity() {}

    // --- getters/setters ---

    public String getVolunteerId() { return volunteerId; }
    public void setVolunteerId(String volunteerId) { this.volunteerId = volunteerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public VolunteerType getVolunteerType() { return volunteerType; }
    public void setVolunteerType(VolunteerType volunteerType) { this.volunteerType = volunteerType; }

    public String getAvailableDays() { return availableDays; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }

    public String getLanguagesSpoken() { return languagesSpoken; }
    public void setLanguagesSpoken(String languagesSpoken) { this.languagesSpoken = languagesSpoken; }

    public String getTargetGroups() { return targetGroups; }
    public void setTargetGroups(String targetGroups) { this.targetGroups = targetGroups; }

    public Integer getCertification() { return certification; }
    public void setCertification(Integer certification) { this.certification = certification; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public Double getMaxWeight() { return maxWeight; }
    public void setMaxWeight(Double maxWeight) { this.maxWeight = maxWeight; }

    public List<TaskEntity> getTasks() { return tasks; }
    public void setTasks(List<TaskEntity> tasks) { this.tasks = tasks; }
}
