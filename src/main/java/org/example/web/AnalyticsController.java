package org.example.web;

import org.example.analytics.RegressionSummary;
import org.example.analytics.TaskRegressionService;
import org.example.service.TaskService;
import org.example.service.VolunteerService;
import org.example.service.dto.TaskDto;
import org.example.service.dto.VolunteerDto;
import org.example.stream.Task;
import org.example.stream.Volunteer;
import org.example.stream.VolunteerTaskStreamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
public class AnalyticsController {

    private final TaskRegressionService regressionService;
    private final VolunteerService volunteerService;
    private final TaskService taskService;
    private final VolunteerTaskStreamService streamService;

    public AnalyticsController(
            TaskRegressionService regressionService,
            VolunteerService volunteerService,
            TaskService taskService,
            VolunteerTaskStreamService streamService
    ) {
        this.regressionService = regressionService;
        this.volunteerService = volunteerService;
        this.taskService = taskService;
        this.streamService = streamService;
    }

    @GetMapping("/analytics")
    public String analytics(
            @RequestParam(required = false) Integer skills,
            @RequestParam(required = false) String skillFilter,
            Model model
    ) {
        RegressionSummary summary = regressionService.buildSummary();
        model.addAttribute("summary", summary);
        model.addAttribute("activePage", "analytics");

        if (skills != null) {
            int safeSkills = Math.max(0, skills);
            model.addAttribute("skills", safeSkills);
            model.addAttribute("prediction", regressionService.predictDuration(safeSkills));
        }

        List<VolunteerDto> volunteerDtos = volunteerService.list(null);
        List<TaskDto> taskDtos = taskService.list();

        List<Volunteer> volunteers = volunteerDtos.stream().map(this::toStreamVolunteer).toList();
        List<Task> tasks = taskDtos.stream().map(this::toStreamTask).toList();

        Map<Volunteer, Long> taskCounts = streamService.taskCountByVolunteer(volunteers, tasks);
        Volunteer topVolunteer = streamService.volunteerWithMostTasks(volunteers, tasks).orElse(null);
        Long topVolunteerCount = topVolunteer == null ? null : taskCounts.getOrDefault(topVolunteer, 0L);

        Map<Volunteer, List<Task>> tasksByVolunteer = streamService.tasksByVolunteerSortedByDurationDesc(volunteers, tasks);
        Map<Integer, Long> ageCounts = streamService.volunteerCountByAge(volunteers);

        List<String> requiredSkills = splitSkills(skillFilter);
        List<Volunteer> filteredVolunteers = streamService.volunteersWithSkillsSortedByAge(volunteers, requiredSkills);

        Map<Volunteer, Integer> totalDurations = streamService.totalDurationByVolunteer(volunteers, tasks);
        List<Volunteer> idleVolunteers = streamService.idleVolunteers(volunteers, tasks);
        List<Volunteer> highSkillVolunteers = streamService.volunteersOnTasksWithThreeOrMoreSkills(volunteers, tasks);

        model.addAttribute("taskCounts", taskCounts.entrySet());
        model.addAttribute("topVolunteer", topVolunteer);
        model.addAttribute("topVolunteerCount", topVolunteerCount);
        model.addAttribute("tasksByVolunteer", tasksByVolunteer.entrySet());
        model.addAttribute("ageCounts", ageCounts.entrySet());
        model.addAttribute("skillFilter", skillFilter);
        model.addAttribute("filteredVolunteers", filteredVolunteers);
        model.addAttribute("totalDurations", totalDurations.entrySet());
        model.addAttribute("idleVolunteers", idleVolunteers);
        model.addAttribute("highSkillVolunteers", highSkillVolunteers);

        return "analytics/regression";
    }

    private Volunteer toStreamVolunteer(VolunteerDto dto) {
        int age = dto.age() != null ? dto.age() : -1;
        List<String> skills = new ArrayList<>();

        if (!containsDigit(dto.experienceLevel())) {
            addIfPresent(skills, dto.experienceLevel());
        }

        addAllIfPresent(skills, dto.languagesSpoken());
        addAllIfPresent(skills, dto.targetGroups());
        addIfPresent(skills, dto.specialization());
        addIfPresent(skills, dto.vehicleType());

        if (dto.volunteerType() != null) {
            skills.add(dto.volunteerType().name());
        }

        List<String> normalizedSkills = skills.stream()
                .filter(AnalyticsController::hasText)
                .distinct()
                .toList();

        return new Volunteer(dto.volunteerId(), dto.fullName(), age, normalizedSkills);
    }

    private Task toStreamTask(TaskDto dto) {
        return new Task(
                dto.taskId(),
                dto.description(),
                dto.requiredSkills(),
                dto.durationH(),
                dto.assignedVolunteerId()
        );
    }

    private boolean containsDigit(String raw) {
        if (!hasText(raw)) {
            return false;
        }

        for (int i = 0; i < raw.length(); i++) {
            if (Character.isDigit(raw.charAt(i))) {
                return true;
            }
        }

        return false;
    }

    private List<String> splitSkills(String raw) {
        if (!hasText(raw)) {
            return List.of();
        }

        return Arrays.stream(raw.split("[,;]"))
                .map(String::trim)
                .filter(AnalyticsController::hasText)
                .toList();
    }

    private static void addIfPresent(List<String> out, String value) {
        if (hasText(value)) {
            out.add(value);
        }
    }

    private static void addAllIfPresent(List<String> out, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }

        for (String value : values) {
            addIfPresent(out, value);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
