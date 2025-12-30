package org.example.analytics;

import java.util.List;

/**
 * Итоговая сводка по агрегированным значениям (аналитика).
 *
 * <p>Используется в {@link AssignmentAnalyticsService} как универсальный результат
 * для разных видов подсчётов (по волонтёрам, мероприятиям, задачам и т.д.).</p>
 *
 * @param counts   полный список элементов (id + label + count), обычно уже отсортированный
 * @param maxCount максимальное значение счётчика среди всех элементов (0, если список пустой)
 * @param top      список лидеров — все элементы, у которых count == maxCount (учёт "ничьих")
 */
public record CountSummary(
        List<EntityCount> counts,
        long maxCount,
        List<EntityCount> top
) {}
