package org.example.service;

import org.example.entity.VolunteerEntity;
import org.example.repository.TaskRepository;
import org.example.repository.VolunteerRepository;
import org.example.service.dto.VolunteerDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Сервис волонтёров: CRUD, поиск, сортировка, удаление по условию. */
@Service
public class VolunteerServiceImpl implements VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final TaskRepository taskRepository;
    private final VolunteerMapper mapper = new VolunteerMapper();

    public VolunteerServiceImpl(VolunteerRepository volunteerRepository, TaskRepository taskRepository) {
        this.volunteerRepository = volunteerRepository;
        this.taskRepository = taskRepository;
    }

    /** Создание волонтёра (проверка уникальности id). */
    @Override
    public VolunteerDto create(VolunteerDto dto) {
        if (volunteerRepository.existsById(dto.volunteerId())) {
            throw new RuntimeException("Волонтёр уже существует: " + dto.volunteerId());
        }

        VolunteerEntity e = new VolunteerEntity();
        mapper.applyDto(e, dto);
        return mapper.toDto(volunteerRepository.save(e));
    }

    /** Получить волонтёра по id. */
    @Override
    public VolunteerDto get(String id) {
        VolunteerEntity e = volunteerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Волонтёр не найден: " + id));
        return mapper.toDto(e);
    }

    /** Список волонтёров с сортировкой (Stream API: sorted + map). */
    @Override
    public List<VolunteerDto> list(String sort) {
        List<VolunteerEntity> all = volunteerRepository.findAll();

        Comparator<VolunteerEntity> cmp = Comparator.comparing(VolunteerEntity::getVolunteerId);

        if (sort != null) {
            switch (sort.toLowerCase(Locale.ROOT)) {
                case "name" -> cmp = Comparator.comparing(VolunteerEntity::getFullName, String::compareToIgnoreCase);
                case "experience" -> cmp = Comparator.comparing(e -> String.valueOf(e.getExperienceLevel()));
                default -> {}
            }
        }

        return all.stream()
                .sorted(cmp)
                .map(mapper::toDto)
                .toList();
    }

    /** Поиск по ключевому слову (делает запрос в репозитории). */
    @Override
    public List<VolunteerDto> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        return volunteerRepository.search(keyword).stream()
                .map(mapper::toDto)
                .toList();
    }

    /** Обновление волонтёра (id фиксируем по path). */
    @Override
    public VolunteerDto update(String id, VolunteerDto dto) {
        VolunteerEntity e = volunteerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Волонтёр не найден: " + id));

        VolunteerDto fixed = new VolunteerDto(
                id,
                dto.fullName(),
                dto.age(),
                dto.contactInfo(),
                dto.experienceLevel(),
                dto.volunteerType(),
                dto.availableDays(),
                dto.languagesSpoken(),
                dto.targetGroups(),
                dto.certification(),
                dto.specialization(),
                dto.vehicleType(),
                dto.maxWeight()
        );

        mapper.applyDto(e, fixed);
        return mapper.toDto(volunteerRepository.save(e));
    }

    /** Удаление волонтёра: сначала отвязываем его задачи, потом удаляем (Transactional). */
    @Override
    @Transactional
    public void delete(String id) {
        VolunteerEntity e = volunteerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Волонтёр не найден: " + id));

        taskRepository.findByVolunteer_VolunteerId(id).forEach(t -> t.setVolunteer(null));

        volunteerRepository.delete(e);
    }

    /** Массовое удаление по условию (Stream API: filter). */
    @Override
    @Transactional
    public int deleteByCondition(String conditionType, String conditionValue) {
        if (conditionType == null || conditionValue == null) return 0;

        List<VolunteerEntity> all = volunteerRepository.findAll();

        List<VolunteerEntity> toDelete = all.stream()
                .filter(v -> {
                    switch (conditionType.toLowerCase(Locale.ROOT)) {
                        case "type" -> {
                            return v.getVolunteerType().name().equalsIgnoreCase(conditionValue);
                        }
                        case "experience" -> {
                            return v.getExperienceLevel() != null
                                    && v.getExperienceLevel().equalsIgnoreCase(conditionValue);
                        }
                        case "id_prefix" -> {
                            return v.getVolunteerId() != null && v.getVolunteerId().startsWith(conditionValue);
                        }
                        case "name_contains" -> {
                            return v.getFullName() != null
                                    && v.getFullName().toLowerCase(Locale.ROOT)
                                    .contains(conditionValue.toLowerCase(Locale.ROOT));
                        }
                        default -> {
                            return false;
                        }
                    }
                })
                .toList();

        for (VolunteerEntity v : toDelete) {
            delete(v.getVolunteerId());
        }

        return toDelete.size();
    }
}
