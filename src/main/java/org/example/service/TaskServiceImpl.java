package org.example.service;

import org.example.entity.TaskEntity;
import org.example.entity.VolunteerEntity;
import org.example.repository.TaskRepository;
import org.example.repository.VolunteerRepository;
import org.example.service.dto.TaskDto;
import org.example.util.ListCodec;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final VolunteerRepository volunteerRepository;

    private final TaskMapper mapper = new TaskMapper();

    public TaskServiceImpl(TaskRepository taskRepository, VolunteerRepository volunteerRepository) {
        this.taskRepository = taskRepository;
        this.volunteerRepository = volunteerRepository;
    }

    @Override
    public TaskDto create(TaskDto dto) {
        if (taskRepository.existsById(dto.taskId())) {
            throw new RuntimeException("Задача уже существует: " + dto.taskId());
        }

        TaskEntity e = new TaskEntity();
        mapper.applyDto(e, dto);

        // Если сразу пришёл assignedVolunteerId — проверим и привяжем.
        if (dto.assignedVolunteerId() != null && !dto.assignedVolunteerId().isBlank()) {
            VolunteerEntity v = volunteerRepository.findById(dto.assignedVolunteerId())
                    .orElseThrow(() -> new RuntimeException("Волонтёр не найден: " + dto.assignedVolunteerId()));

            // Проверка “подходит/не подходит” — логика та же, что у тебя в ЛР6.
            if (!isVolunteerSuitable(dto.requiredSkills(), v)) {
                throw new RuntimeException("Волонтёр " + v.getFullName() + " не подходит для задачи");
            }

            e.setVolunteer(v);
        }

        return mapper.toDto(taskRepository.save(e));
    }
//вытаскиваем энтити в дто
    @Override
    public TaskDto get(String id) {
        TaskEntity e = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Задача не найдена: " + id));
        return mapper.toDto(e);
    }

    @Override
    public List<TaskDto> list() {
        return taskRepository.findAll().stream()
                .sorted((a, b) -> a.getTaskId().compareToIgnoreCase(b.getTaskId()))
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public TaskDto update(String id, TaskDto dto) {
        TaskEntity e = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Задача не найдена: " + id));

        // taskId менять не даём — фиксируем по URL
        TaskDto fixed = new TaskDto(id, dto.description(), dto.durationH(), dto.requiredSkills(), dto.assignedVolunteerId());
        mapper.applyDto(e, fixed);

        // При update назначение не трогаем автоматически — чтобы не было сюрпризов.
        // Для назначения отдельный endpoint assign().
        return mapper.toDto(taskRepository.save(e));
    }

    @Override
    public void delete(String id) {
        taskRepository.deleteById(id);
    }

    @Override
    @Transactional
    public TaskDto assign(String taskId, String volunteerId) {
        TaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Задача не найдена: " + taskId));

        VolunteerEntity volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(() -> new RuntimeException("Волонтёр не найден: " + volunteerId));

        List<String> skills = ListCodec.decode(task.getRequiredSkills());
        if (!isVolunteerSuitable(skills, volunteer)) {
            throw new RuntimeException("Волонтёр " + volunteer.getFullName() + " не подходит для задачи");
        }

        task.setVolunteer(volunteer);
        return mapper.toDto(task);
    }

    /**
     * Проверка “подходит ли волонтёр под требования задачи”
     */
    private boolean isVolunteerSuitable(List<String> requiredSkills, VolunteerEntity v) {
        if (requiredSkills == null) return true;

        for (String req : requiredSkills) {
            if (req == null || req.isBlank()) continue;

            boolean has = false;

            // 1) общий случай: опыт
            if (v.getExperienceLevel() != null && v.getExperienceLevel().equalsIgnoreCase(req)) {
                has = true;
            }

            // 2) медик: специализация / сертификация
            if (!has && v.getVolunteerType() != null && v.getVolunteerType().name().equalsIgnoreCase("MEDICAL")) {
                if (v.getSpecialization() != null && v.getSpecialization().equalsIgnoreCase(req)) has = true;
                if (!has && req.equalsIgnoreCase("Сертификация") && v.getCertification() != null && v.getCertification() == 1) has = true;
            }

            // 3) доставка: тип транспорта
            if (!has && v.getVolunteerType() != null && v.getVolunteerType().name().equalsIgnoreCase("DELIVERY")) {
                if (v.getVehicleType() != null && v.getVehicleType().equalsIgnoreCase(req)) has = true;
            }

            // 4) соц.помощь: язык или целевая группа
            if (!has && v.getVolunteerType() != null && v.getVolunteerType().name().equalsIgnoreCase("SUPPORT")) {
                var langs = ListCodec.decode(v.getLanguagesSpoken());
                var groups = ListCodec.decode(v.getTargetGroups());

                if (langs.stream().anyMatch(x -> x.equalsIgnoreCase(req))) has = true;
                if (!has && groups.stream().anyMatch(x -> x.equalsIgnoreCase(req))) has = true;
            }

            if (!has) return false;
        }

        return true;
    }
}
