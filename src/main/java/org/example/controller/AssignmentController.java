package org.example.controller;

import org.example.service.AssignmentService;
import org.example.service.dto.AssignmentDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API для CRUD-операций с назначениями (Assignment). */
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    /** Бизнес-логика работы с назначениями. */
    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    /** Создать назначение (volunteer + task + event, дата/статус могут быть по умолчанию). */
    @PostMapping
    public AssignmentDto create(@RequestBody AssignmentDto dto) {
        return assignmentService.create(dto);
    }

    /** Получить назначение по id. */
    @GetMapping("/{id}")
    public AssignmentDto get(@PathVariable String id) {
        return assignmentService.get(id);
    }

    /** Список всех назначений. */
    @GetMapping
    public List<AssignmentDto> list() {
        return assignmentService.list();
    }

    /** Обновить назначение по id (например, статус/дату/ссылки). */
    @PutMapping("/{id}")
    public AssignmentDto update(@PathVariable String id, @RequestBody AssignmentDto dto) {
        return assignmentService.update(id, dto);
    }

    /** Удалить назначение по id. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        assignmentService.delete(id);
    }
}
