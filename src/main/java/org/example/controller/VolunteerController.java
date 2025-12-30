package org.example.controller;

import org.example.service.VolunteerService;
import org.example.service.dto.VolunteerDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API для волонтёров: CRUD, поиск, сортировка, удаление по условию. */
@RestController
@RequestMapping("/api/volunteers") // базовый путь для запросов к волонтёрам
public class VolunteerController {

    /** Сервис с бизнес-логикой по волонтёрам. */
    private final VolunteerService volunteerService;

    public VolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    /** Создать волонтёра. */
    @PostMapping
    public VolunteerDto create(@RequestBody VolunteerDto dto) {
        return volunteerService.create(dto);
    }

    /** Получить волонтёра по id. */
    @GetMapping("/{id}")
    public VolunteerDto get(@PathVariable String id) {
        return volunteerService.get(id);
    }

    /** Список волонтёров (опционально сортировка: sort=...). */
    @GetMapping
    public List<VolunteerDto> list(@RequestParam(required = false) String sort) {
        return volunteerService.list(sort);
    }

    /** Поиск волонтёров по ключевому слову. */
    @GetMapping("/search")
    public List<VolunteerDto> search(@RequestParam String keyword) {
        return volunteerService.search(keyword);
    }

    /** Обновить волонтёра по id. */
    @PutMapping("/{id}")
    public VolunteerDto update(@PathVariable String id, @RequestBody VolunteerDto dto) {
        return volunteerService.update(id, dto);
    }

    /** Удалить волонтёра по id. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        volunteerService.delete(id);
    }

    /** Массовое удаление по условию (тип/опыт/id-префикс/подстрока ФИО) → число удалённых. */
    @DeleteMapping("/by-condition")
    public int deleteByCondition(@RequestParam String type, @RequestParam String value) {
        return volunteerService.deleteByCondition(type, value);
    }
}
