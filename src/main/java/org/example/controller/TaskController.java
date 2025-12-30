package org.example.controller;

import org.example.service.TaskService;
import org.example.service.dto.TaskDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API для задач (Task): CRUD + назначение волонтёра на задачу. */
@RestController
@RequestMapping("/api/tasks") // базовый путь для запросов к задачам
public class TaskController {

    /** Сервис с бизнес-логикой по задачам. */
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** Создать задачу. */
    @PostMapping
    public TaskDto create(@RequestBody TaskDto dto) {
        return taskService.create(dto);
    }

    /** Получить задачу по id. */
    @GetMapping("/{id}")
    public TaskDto get(@PathVariable String id) {
        return taskService.get(id);
    }

    /** Список всех задач. */
    @GetMapping
    public List<TaskDto> list() {
        return taskService.list();
    }

    /** Обновить задачу по id. */
    @PutMapping("/{id}")
    public TaskDto update(@PathVariable String id, @RequestBody TaskDto dto) {
        return taskService.update(id, dto);
    }

    /** Удалить задачу по id. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        taskService.delete(id);
    }

    /** Назначить волонтёра на задачу (с проверкой требований в сервисе). */
    @PutMapping("/{taskId}/assign/{volunteerId}")
    public TaskDto assign(@PathVariable String taskId, @PathVariable String volunteerId) {
        return taskService.assign(taskId, volunteerId);
    }
}
