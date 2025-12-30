package org.example.controller;

import org.example.service.EventService;
import org.example.service.dto.EventDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API для мероприятий (Event): CRUD операции. */
@RestController
@RequestMapping("/api/events")
public class EventController {

    /** Бизнес-логика работы с мероприятиями. */
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /** Создать мероприятие. */
    @PostMapping
    public EventDto create(@RequestBody EventDto dto) {
        return eventService.create(dto);
    }

    /** Получить мероприятие по id. */
    @GetMapping("/{id}")
    public EventDto get(@PathVariable String id) {
        return eventService.get(id);
    }

    /** Список всех мероприятий. */
    @GetMapping
    public List<EventDto> list() {
        return eventService.list();
    }

    /** Обновить мероприятие по id (название/дата/место/список волонтёров и т.д.). */
    @PutMapping("/{id}")
    public EventDto update(@PathVariable String id, @RequestBody EventDto dto) {
        return eventService.update(id, dto);
    }

    /** Удалить мероприятие по id. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        eventService.delete(id);
    }
}
