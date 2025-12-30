package org.example.service;

import org.example.entity.EventEntity;
import org.example.service.dto.EventDto;
import org.example.util.ListCodec;

/** Маппер мероприятий: EventEntity <-> EventDto (volunteerIds кодируем/декодируем). */
public class EventMapper {

    /** Entity -> DTO (volunteerIds декодируем в список). */
    public EventDto toDto(EventEntity e) {
        return new EventDto(
                e.getEventId(),
                e.getName(),
                e.getEventDate(),
                e.getLocation(),
                ListCodec.decode(e.getVolunteerIds())
        );
    }

    /** DTO -> Entity (volunteerIds кодируем строкой для хранения в БД). */
    public void applyDto(EventEntity e, EventDto dto) {
        e.setEventId(dto.eventId());
        e.setName(dto.name());
        e.setEventDate(dto.eventDate());
        e.setLocation(dto.location());
        e.setVolunteerIds(ListCodec.encode(dto.volunteerIds()));
    }
}
