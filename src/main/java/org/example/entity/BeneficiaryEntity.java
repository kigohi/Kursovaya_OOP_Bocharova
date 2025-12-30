package org.example.entity;

import jakarta.persistence.*;

/** Подопечный (получатель помощи) волонтёрского центра. */
@Entity
@Table(name = "beneficiaries")
public class BeneficiaryEntity {

    /** Уникальный идентификатор подопечного. */
    @Id
    @Column(name = "beneficiary_id", length = 32)
    private String beneficiaryId;

    /** Имя (обязательное). */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /** Фамилия (обязательное). */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /** Адрес подопечного (опционально). */
    @Column(name = "address")
    private String address;

    /** Потребности подопечного (список в виде закодированной строки). */
    @Lob
    @Column(name = "needs")
    private String needs; // encoded

    /** Закреплённый волонтёр (может быть не задан). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_volunteer_id")
    private VolunteerEntity assignedVolunteer;

    public BeneficiaryEntity() {}

    public String getBeneficiaryId() { return beneficiaryId; }
    public void setBeneficiaryId(String beneficiaryId) { this.beneficiaryId = beneficiaryId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNeeds() { return needs; }
    public void setNeeds(String needs) { this.needs = needs; }

    public VolunteerEntity getAssignedVolunteer() { return assignedVolunteer; }
    public void setAssignedVolunteer(VolunteerEntity assignedVolunteer) { this.assignedVolunteer = assignedVolunteer; }
}
