package org.example.repository;

import org.example.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Репозиторий мероприятий: стандартные CRUD-операции. */
public interface EventRepository extends JpaRepository<EventEntity, String> {}
