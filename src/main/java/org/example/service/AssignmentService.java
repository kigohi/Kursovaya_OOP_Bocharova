package org.example.service;

import org.example.service.dto.AssignmentDto;

import java.util.List;

/** Сервис назначений: CRUD-операции с Assignment через DTO. */
public interface AssignmentService {
    AssignmentDto create(AssignmentDto dto);
    AssignmentDto get(String id);
    List<AssignmentDto> list();
    AssignmentDto update(String id, AssignmentDto dto);
    void delete(String id);
}
