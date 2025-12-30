package org.example.repository;

import org.example.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Репозиторий задач + метод для поиска задач конкретного волонтёра. */
public interface TaskRepository extends JpaRepository<TaskEntity, String> {

    /** Возвращает все задачи, назначенные волонтёру с указанным volunteerId. */
    List<TaskEntity> findByVolunteer_VolunteerId(String volunteerId);
}
