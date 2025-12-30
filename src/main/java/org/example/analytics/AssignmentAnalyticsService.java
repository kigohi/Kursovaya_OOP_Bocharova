package org.example.analytics;

import org.example.entity.AssignmentEntity;
import org.example.entity.AssignmentStatus;
import org.example.entity.EventEntity;
import org.example.entity.TaskEntity;
import org.example.entity.VolunteerEntity;
import org.example.repository.AssignmentRepository;
import org.example.repository.EventRepository;
import org.example.repository.TaskRepository;
import org.example.repository.VolunteerRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Сервис аналитики по назначениям (Assignment).
 *
 * <p>Назначение связывает волонтёра, задачу и мероприятие.
 * Данный сервис формирует агрегированные показатели, которые используются в API/страницах аналитики:</p>
 * <ul>
 *   <li>количество назначений по каждому волонтёру</li>
 *   <li>число уникальных волонтёров по каждому мероприятию</li>
 *   <li>число уникальных волонтёров по каждой задаче</li>
 *   <li>количество отменённых назначений по волонтёрам</li>
 * </ul>
 *
 * <p>Результаты возвращаются в виде {@link CountSummary}:
 * полный список значений, максимальное значение и список "лидеров" (всех сущностей с максимумом).</p>
 */
@Service
public class AssignmentAnalyticsService {

    /** Репозиторий назначений (основной источник фактов для аналитики). */
    private final AssignmentRepository assignmentRepository;

    /** Репозиторий волонтёров (нужен для "нулевой" инициализации и подписей). */
    private final VolunteerRepository volunteerRepository;

    /** Репозиторий мероприятий (для инициализации и подписей). */
    private final EventRepository eventRepository;

    /** Репозиторий задач (для инициализации и подписей). */
    private final TaskRepository taskRepository;

    public AssignmentAnalyticsService(
            AssignmentRepository assignmentRepository,
            VolunteerRepository volunteerRepository,
            EventRepository eventRepository,
            TaskRepository taskRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.volunteerRepository = volunteerRepository;
        this.eventRepository = eventRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Подсчитывает количество назначений по каждому волонтёру.
     *
     * <p>Важно: сначала инициализируются все волонтёры из справочника (с нулём),
     * чтобы в выдаче присутствовали даже те, у кого пока нет назначений.</p>
     *
     * @return сводка по количеству назначений на волонтёра
     */
    public CountSummary assignmentsByVolunteer() {
        // counts: volunteerId -> количество назначений
        Map<String, Long> counts = new LinkedHashMap<>();
        // labels: volunteerId -> читаемая подпись (ФИО) для отображения
        Map<String, String> labels = new HashMap<>();

        // 1) Инициализация: добавляем всех волонтёров (0 назначений по умолчанию)
        for (VolunteerEntity v : volunteerRepository.findAll()) {
            if (v.getVolunteerId() == null) {
                // пропускаем некорректные записи без id
                continue;
            }
            counts.put(v.getVolunteerId(), 0L);
            labels.put(v.getVolunteerId(), labelOrId(v.getFullName(), v.getVolunteerId()));
        }

        // 2) Подсчёт фактических назначений из таблицы assignments
        for (AssignmentEntity a : assignmentRepository.findAll()) {
            if (a.getVolunteer() == null || a.getVolunteer().getVolunteerId() == null) {
                continue;
            }
            String volunteerId = a.getVolunteer().getVolunteerId();

            // merge увеличивает счётчик (если ключ отсутствовал — создаёт)
            counts.merge(volunteerId, 1L, Long::sum);

            // если подписи нет (волонтёр не был в справочнике) — используем id как подпись
            labels.putIfAbsent(volunteerId, volunteerId);
        }

        return buildSummary(counts, labels);
    }

    /**
     * Подсчитывает количество уникальных волонтёров, задействованных в каждом мероприятии.
     *
     * <p>Считаются уникальные volunteerId в рамках одного eventId.</p>
     *
     * @return сводка: мероприятие -> число уникальных волонтёров
     */
    public CountSummary volunteersByEvent() {
        // volunteersByEvent: eventId -> множество уникальных volunteerId
        Map<String, Set<String>> volunteersByEvent = new LinkedHashMap<>();
        // labels: eventId -> читаемая подпись (название мероприятия)
        Map<String, String> labels = new HashMap<>();

        // 1) Инициализация: добавляем все мероприятия (пустые множества)
        for (EventEntity event : eventRepository.findAll()) {
            if (event.getEventId() == null) {
                continue;
            }
            volunteersByEvent.put(event.getEventId(), new HashSet<>());
            labels.put(event.getEventId(), labelOrId(event.getName(), event.getEventId()));
        }

        // 2) Заполняем множества по данным назначений
        for (AssignmentEntity a : assignmentRepository.findAll()) {
            if (a.getEvent() == null || a.getVolunteer() == null) {
                continue;
            }
            String eventId = a.getEvent().getEventId();
            String volunteerId = a.getVolunteer().getVolunteerId();
            if (eventId == null || volunteerId == null) {
                continue;
            }

            // computeIfAbsent на случай, если eventId появился только через assignments
            volunteersByEvent.computeIfAbsent(eventId, key -> new HashSet<>()).add(volunteerId);
            labels.putIfAbsent(eventId, eventId);
        }

        // 3) Преобразуем множества в количества
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : volunteersByEvent.entrySet()) {
            counts.put(entry.getKey(), (long) entry.getValue().size());
        }

        return buildSummary(counts, labels);
    }

    /**
     * Подсчитывает количество уникальных волонтёров, которые назначались на каждую задачу.
     *
     * @return сводка: задача -> число уникальных волонтёров
     */
    public CountSummary volunteersByTask() {
        // volunteersByTask: taskId -> множество уникальных volunteerId
        Map<String, Set<String>> volunteersByTask = new LinkedHashMap<>();
        // labels: taskId -> читаемая подпись (описание задачи)
        Map<String, String> labels = new HashMap<>();

        // 1) Инициализация: добавляем все задачи
        for (TaskEntity task : taskRepository.findAll()) {
            if (task.getTaskId() == null) {
                continue;
            }
            volunteersByTask.put(task.getTaskId(), new HashSet<>());
            labels.put(task.getTaskId(), labelOrId(task.getDescription(), task.getTaskId()));
        }

        // 2) Заполняем множества по данным назначений
        for (AssignmentEntity a : assignmentRepository.findAll()) {
            if (a.getTask() == null || a.getVolunteer() == null) {
                continue;
            }
            String taskId = a.getTask().getTaskId();
            String volunteerId = a.getVolunteer().getVolunteerId();
            if (taskId == null || volunteerId == null) {
                continue;
            }

            volunteersByTask.computeIfAbsent(taskId, key -> new HashSet<>()).add(volunteerId);
            labels.putIfAbsent(taskId, taskId);
        }

        // 3) Преобразуем множества в количества
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : volunteersByTask.entrySet()) {
            counts.put(entry.getKey(), (long) entry.getValue().size());
        }

        return buildSummary(counts, labels);
    }

    /**
     * Подсчитывает количество отменённых назначений (status=CANCELLED) по каждому волонтёру.
     *
     * <p>Как и в {@link #assignmentsByVolunteer()}, инициализируются все волонтёры с нулём.</p>
     *
     * @return сводка: волонтёр -> число отменённых назначений
     */
    public CountSummary cancelledAssignmentsByVolunteer() {
        Map<String, Long> counts = new LinkedHashMap<>();
        Map<String, String> labels = new HashMap<>();

        // 1) Инициализация волонтёров (0 отменённых назначений)
        for (VolunteerEntity v : volunteerRepository.findAll()) {
            if (v.getVolunteerId() == null) {
                continue;
            }
            counts.put(v.getVolunteerId(), 0L);
            labels.put(v.getVolunteerId(), labelOrId(v.getFullName(), v.getVolunteerId()));
        }

        // 2) Считаем только назначения со статусом CANCELLED
        for (AssignmentEntity a : assignmentRepository.findAll()) {
            if (a.getStatus() != AssignmentStatus.CANCELLED) {
                continue;
            }
            if (a.getVolunteer() == null || a.getVolunteer().getVolunteerId() == null) {
                continue;
            }
            String volunteerId = a.getVolunteer().getVolunteerId();
            counts.merge(volunteerId, 1L, Long::sum);
            labels.putIfAbsent(volunteerId, volunteerId);
        }

        return buildSummary(counts, labels);
    }

    /**
     * Формирует итоговую сводку {@link CountSummary}:
     * <ul>
     *   <li>преобразует пары id->count в список {@link EntityCount}</li>
     *   <li>сортирует по убыванию count, затем по label, затем по id</li>
     *   <li>определяет максимальное значение и список лидеров (всех с max)</li>
     * </ul>
     */
    private CountSummary buildSummary(Map<String, Long> counts, Map<String, String> labels) {
        // Компаратор: сначала по убыванию count, затем по label/id (регистронезависимо)
        Comparator<EntityCount> comparator = Comparator
                .comparingLong(EntityCount::count)
                .reversed()
                .thenComparing(EntityCount::label, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(EntityCount::id, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

        // Полный список значений (all)
        List<EntityCount> all = counts.entrySet().stream()
                .map(entry -> new EntityCount(
                        entry.getKey(),
                        labelOrId(labels.get(entry.getKey()), entry.getKey()),
                        entry.getValue()
                ))
                .sorted(comparator)
                .toList();

        // Максимум (если список пустой — 0)
        long max = all.isEmpty() ? 0 : all.get(0).count();

        // Топ: все элементы с максимальным значением (учёт "ничьих")
        List<EntityCount> top = all.stream()
                .filter(item -> item.count() == max)
                .toList();

        return new CountSummary(all, max, top);
    }

    /**
     * Возвращает "красивую" подпись, если она задана, иначе использует fallback (обычно id).
     */
    private String labelOrId(String label, String fallback) {
        if (label == null || label.isBlank()) {
            return fallback;
        }
        return label;
    }
}
