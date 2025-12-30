package org.example.repository;

import org.example.entity.AssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Репозиторий для работы с назначениями (Assignment): стандартные CRUD-операции через Spring Data JPA. */
public interface AssignmentRepository extends JpaRepository<AssignmentEntity, String> {}
