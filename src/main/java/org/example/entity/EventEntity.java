package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Мероприятие волонтёрского центра. */
@Entity
@Table(name = "events")
public class EventEntity {

    /** Уникальный идентификатор мероприятия. */
    @Id
    @Column(name = "event_id", length = 32)
    private String eventId;

    /** Название мероприятия (обязательное). */
    @Column(name = "name", nullable = false)
    private String name;

    /** Дата и время проведения (опционально). */
    @Column(name = "event_date")
    private LocalDateTime eventDate;

    /** Место проведения (опционально). */
    @Column(name = "location")
    private String location;

    /** Список id волонтёров, связанных с мероприятием (закодированная строка). */
    @Lob
    @Column(name = "volunteer_ids")
    private String volunteerIds; // encoded

    public EventEntity() {}

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getVolunteerIds() { return volunteerIds; }
    public void setVolunteerIds(String volunteerIds) { this.volunteerIds = volunteerIds; }
}
