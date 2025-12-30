package org.example.web;

import org.example.service.TaskService;
import org.example.service.VolunteerService;
import org.example.service.dto.TaskDto;
import org.example.service.dto.VolunteerDto;
import org.example.web.form.AssignForm;
import org.example.web.form.TaskForm;
import org.example.web.util.FormUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tasks")
public class TaskPageController {

    private final TaskService taskService;
    private final VolunteerService volunteerService;

    public TaskPageController(TaskService taskService, VolunteerService volunteerService) {
        this.taskService = taskService;
        this.volunteerService = volunteerService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        List<TaskDto> tasks = taskService.list();
        Map<String, String> volunteerNames = volunteerService.list(null).stream()
                .collect(Collectors.toMap(
                        VolunteerDto::volunteerId,
                        VolunteerDto::fullName,
                        (left, right) -> left
                ));

        model.addAttribute("tasks", tasks);
        model.addAttribute("volunteerNames", volunteerNames);
        model.addAttribute("status", status);
        model.addAttribute("activePage", "tasks");
        return "tasks/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new TaskForm());
        model.addAttribute("mode", "create");
        model.addAttribute("volunteers", volunteerService.list(null));
        model.addAttribute("activePage", "tasks");
        return "tasks/form";
    }

    @PostMapping
    public String create(
            @ModelAttribute("form") TaskForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors() || missingRequired(form, true)) {
            model.addAttribute("error", true);
            model.addAttribute("mode", "create");
            model.addAttribute("volunteers", volunteerService.list(null));
            model.addAttribute("activePage", "tasks");
            return "tasks/form";
        }

        try {
            taskService.create(toDto(form.getTaskId(), form, form.getAssignedVolunteerId()));
            redirectAttributes.addAttribute("status", "created");
            return "redirect:/tasks";
        } catch (RuntimeException ex) {
            model.addAttribute("error", true);
            model.addAttribute("mode", "create");
            model.addAttribute("volunteers", volunteerService.list(null));
            model.addAttribute("activePage", "tasks");
            return "tasks/form";
        }
    }

    @GetMapping("/{id}")
    public String details(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            Model model
    ) {
        TaskDto task = taskService.get(id);
        VolunteerDto assigned = null;

        if (task.assignedVolunteerId() != null && !task.assignedVolunteerId().isBlank()) {
            try {
                assigned = volunteerService.get(task.assignedVolunteerId());
            } catch (RuntimeException ex) {
                assigned = null;
            }
        }

        model.addAttribute("task", task);
        model.addAttribute("assignedVolunteer", assigned);
        model.addAttribute("status", status);
        model.addAttribute("activePage", "tasks");
        return "tasks/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        TaskDto task = taskService.get(id);
        model.addAttribute("form", toForm(task));
        model.addAttribute("mode", "edit");
        model.addAttribute("assignedVolunteerId", task.assignedVolunteerId());
        model.addAttribute("activePage", "tasks");
        return "tasks/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable String id,
            @ModelAttribute("form") TaskForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        TaskDto existing = taskService.get(id);
        if (bindingResult.hasErrors() || missingRequired(form, false)) {
            model.addAttribute("error", true);
            model.addAttribute("mode", "edit");
            model.addAttribute("assignedVolunteerId", existing.assignedVolunteerId());
            model.addAttribute("activePage", "tasks");
            return "tasks/form";
        }

        try {
            taskService.update(id, toDto(id, form, existing.assignedVolunteerId()));
            redirectAttributes.addAttribute("status", "updated");
            return "redirect:/tasks/" + id;
        } catch (RuntimeException ex) {
            model.addAttribute("error", true);
            model.addAttribute("mode", "edit");
            model.addAttribute("assignedVolunteerId", existing.assignedVolunteerId());
            model.addAttribute("activePage", "tasks");
            return "tasks/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            taskService.delete(id);
            redirectAttributes.addAttribute("status", "deleted");
        } catch (RuntimeException ex) {
            redirectAttributes.addAttribute("status", "error");
        }
        return "redirect:/tasks";
    }

    @GetMapping("/{id}/assign")
    public String assignForm(@PathVariable String id, Model model) {
        TaskDto task = taskService.get(id);
        model.addAttribute("task", task);
        model.addAttribute("form", new AssignForm());
        model.addAttribute("volunteers", volunteerService.list(null));
        model.addAttribute("activePage", "tasks");
        return "tasks/assign";
    }

    @PostMapping("/{id}/assign")
    public String assign(
            @PathVariable String id,
            @ModelAttribute("form") AssignForm form,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (isBlank(form.getVolunteerId())) {
            model.addAttribute("error", true);
            model.addAttribute("task", taskService.get(id));
            model.addAttribute("volunteers", volunteerService.list(null));
            model.addAttribute("activePage", "tasks");
            return "tasks/assign";
        }

        try {
            taskService.assign(id, form.getVolunteerId());
            redirectAttributes.addAttribute("status", "assigned");
            return "redirect:/tasks/" + id;
        } catch (RuntimeException ex) {
            model.addAttribute("error", true);
            model.addAttribute("task", taskService.get(id));
            model.addAttribute("volunteers", volunteerService.list(null));
            model.addAttribute("activePage", "tasks");
            return "tasks/assign";
        }
    }

    private TaskForm toForm(TaskDto dto) {
        TaskForm form = new TaskForm();
        form.setTaskId(dto.taskId());
        form.setDescription(dto.description());
        form.setDurationH(dto.durationH());
        form.setRequiredSkills(FormUtils.joinList(dto.requiredSkills()));
        return form;
    }

    private TaskDto toDto(String id, TaskForm form, String assignedVolunteerId) {
        int duration = form.getDurationH() != null ? form.getDurationH() : 0;
        return new TaskDto(
                id,
                form.getDescription(),
                duration,
                FormUtils.splitList(form.getRequiredSkills()),
                assignedVolunteerId
        );
    }

    private boolean missingRequired(TaskForm form, boolean requireId) {
        if (requireId && isBlank(form.getTaskId())) {
            return true;
        }
        return isBlank(form.getDescription());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
