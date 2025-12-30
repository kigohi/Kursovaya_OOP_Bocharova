package org.example.stream;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Примеры аналитики на Stream API по волонтёрам и задачам (группировки/фильтры/суммы). */
@Service
public class VolunteerTaskStreamService {

    /** Сколько задач у каждого волонтёра (даже если 0). */
    public Map<Volunteer, Long> taskCountByVolunteer(List<Volunteer> volunteers, List<Task> tasks) {
        // groupingBy + counting: assignedVolunteerId -> кол-во задач
        Map<String, Long> counts = tasks.stream()
                .filter(task -> hasText(task.assignedVolunteerId()))
                .collect(Collectors.groupingBy(Task::assignedVolunteerId, Collectors.counting()));

        // toMap: Volunteer -> count (сохраняем порядок LinkedHashMap)
        return volunteers.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        volunteer -> counts.getOrDefault(volunteer.volunteerId(), 0L),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    /** Волонтёр с максимальным числом задач. */
    public Optional<Volunteer> volunteerWithMostTasks(List<Volunteer> volunteers, List<Task> tasks) {
        return taskCountByVolunteer(volunteers, tasks).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    /** Задачи по волонтёрам, внутри отсортированы по длительности по убыванию. */
    public Map<Volunteer, List<Task>> tasksByVolunteerSortedByDurationDesc(List<Volunteer> volunteers, List<Task> tasks) {
        // groupingBy + collectingAndThen: сначала группируем, потом сортируем список задач
        Map<String, List<Task>> sorted = tasks.stream()
                .filter(task -> hasText(task.assignedVolunteerId()))
                .collect(Collectors.groupingBy(
                        Task::assignedVolunteerId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(Task::duration).reversed())
                                        .toList()
                        )
                ));

        return volunteers.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        volunteer -> sorted.getOrDefault(volunteer.volunteerId(), List.of()),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    /** Сколько волонтёров каждого возраста (age -> count). */
    public Map<Integer, Long> volunteerCountByAge(List<Volunteer> volunteers) {
        return volunteers.stream()
                .collect(Collectors.groupingBy(Volunteer::age, TreeMap::new, Collectors.counting()));
    }

    /** Волонтёры, у которых есть хотя бы один из нужных навыков, отсортированы по возрасту. */
    public List<Volunteer> volunteersWithSkillsSortedByAge(List<Volunteer> volunteers, Collection<String> requiredSkills) {
        Set<String> normalized = normalizeSkills(requiredSkills);
        if (normalized.isEmpty()) {
            return List.of();
        }

        return volunteers.stream()
                .filter(volunteer -> volunteer.skills().stream()
                        .map(VolunteerTaskStreamService::normalize)
                        .anyMatch(normalized::contains))
                .sorted(Comparator.comparingInt(Volunteer::age))
                .toList();
    }

    /** Суммарная длительность задач по каждому волонтёру. */
    public Map<Volunteer, Integer> totalDurationByVolunteer(List<Volunteer> volunteers, List<Task> tasks) {
        // groupingBy + summingInt: assignedVolunteerId -> сумма duration
        Map<String, Integer> totals = tasks.stream()
                .filter(task -> hasText(task.assignedVolunteerId()))
                .collect(Collectors.groupingBy(
                        Task::assignedVolunteerId,
                        Collectors.summingInt(Task::duration)
                ));

        return volunteers.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        volunteer -> totals.getOrDefault(volunteer.volunteerId(), 0),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    /** Волонтёры без назначенных задач. */
    public List<Volunteer> idleVolunteers(List<Volunteer> volunteers, List<Task> tasks) {
        // set активных volunteerId из задач
        Set<String> activeIds = tasks.stream()
                .map(Task::assignedVolunteerId)
                .filter(VolunteerTaskStreamService::hasText)
                .collect(Collectors.toSet());

        return volunteers.stream()
                .filter(volunteer -> !activeIds.contains(volunteer.volunteerId()))
                .toList();
    }

    /** Волонтёры, которые работают на задачах с минимум N различными навыками. */
    public List<Volunteer> volunteersOnTasksWithAtLeastSkills(List<Volunteer> volunteers, List<Task> tasks, int minSkills) {
        int safeMin = Math.max(0, minSkills);

        Set<String> ids = tasks.stream()
                .filter(task -> hasText(task.assignedVolunteerId()))
                .filter(task -> distinctSkillCount(task) >= safeMin) // distinct + count
                .map(Task::assignedVolunteerId)
                .collect(Collectors.toSet());

        return volunteers.stream()
                .filter(volunteer -> ids.contains(volunteer.volunteerId()))
                .toList();
    }

    /** Частный случай: минимум 3 навыка. */
    public List<Volunteer> volunteersOnTasksWithThreeOrMoreSkills(List<Volunteer> volunteers, List<Task> tasks) {
        return volunteersOnTasksWithAtLeastSkills(volunteers, tasks, 3);
    }

    /** Кол-во уникальных навыков у задачи (distinct().count()). */
    private static long distinctSkillCount(Task task) {
        return task.requiredSkills().stream()
                .filter(VolunteerTaskStreamService::hasText)
                .map(VolunteerTaskStreamService::normalize)
                .distinct()
                .count();
    }

    /** Нормализация списка навыков (trim + lower) в Set. */
    private static Set<String> normalizeSkills(Collection<String> skills) {
        if (skills == null) {
            return Set.of();
        }

        return skills.stream()
                .filter(VolunteerTaskStreamService::hasText)
                .map(VolunteerTaskStreamService::normalize)
                .collect(Collectors.toSet());
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
