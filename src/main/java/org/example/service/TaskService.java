package org.example.service;

//интерфейс взаимодействия с задачами хранит все основные методы которые реализует другой класс

import org.example.service.dto.TaskDto;

import java.util.List;

public interface TaskService {
    TaskDto create(TaskDto dto);
    TaskDto get(String id);
    List<TaskDto> list();
    TaskDto update(String id, TaskDto dto);
    void delete(String id);

    TaskDto assign(String taskId, String volunteerId);
}
