package org.example.service;

import org.example.entity.EventEntity;
import org.example.repository.EventRepository;
import org.example.service.dto.EventDto;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/** Реализация сервиса мероприятий: CRUD + сортировка списка. */
@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventMapper mapper = new EventMapper();

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /** Создать мероприятие (id должен быть уникальным). */
    @Override
    public EventDto create(EventDto dto) {
        if (eventRepository.existsById(dto.eventId())) {
            throw new RuntimeException("Event already exists: " + dto.eventId());
        }

        EventEntity e = new EventEntity();
        mapper.applyDto(e, dto);
        return mapper.toDto(eventRepository.save(e));
    }

    /** Получить мероприятие по id. */
    @Override
    public EventDto get(String id) {
        EventEntity e = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found: " + id));
        return mapper.toDto(e);
    }

    /** Список мероприятий (Stream API: sorted + map -> DTO). */
    @Override
    public List<EventDto> list() {
        Comparator<EventEntity> cmp = Comparator.comparing(
                EventEntity::getEventId,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
        );
        return eventRepository.findAll().stream()
                .sorted(cmp)
                .map(mapper::toDto)
                .toList();
    }

    /** Обновить мероприятие (id берём из path). */
    @Override
    public EventDto update(String id, EventDto dto) {
        EventEntity e = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found: " + id));

        EventDto fixed = new EventDto(
                id,
                dto.name(),
                dto.eventDate(),
                dto.location(),
                dto.volunteerIds()
        );

        mapper.applyDto(e, fixed);
        return mapper.toDto(eventRepository.save(e));
    }

    /** Удалить мероприятие по id. */
    @Override
    public void delete(String id) {
        eventRepository.deleteById(id);
    }
}
