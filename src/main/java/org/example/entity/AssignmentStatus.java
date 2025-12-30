package org.example.entity;

/** Статус назначения волонтёра на задачу. */
public enum AssignmentStatus {
    /** Назначено, но выполнение ещё не начато. */
    ASSIGNED,
    /** Выполнение задачи в процессе. */
    IN_PROGRESS,
    /** Задача выполнена. */
    COMPLETED,
    /** Назначение отменено. */
    CANCELLED
}
