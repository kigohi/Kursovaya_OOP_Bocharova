package org.example.service;

import org.example.service.dto.EventDto;

import java.util.List;

public interface EventService {
    EventDto create(EventDto dto);
    EventDto get(String id);
    List<EventDto> list();
    EventDto update(String id, EventDto dto);
    void delete(String id);
}
