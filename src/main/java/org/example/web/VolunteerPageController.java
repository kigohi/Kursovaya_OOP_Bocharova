package org.example.web;

import org.example.entity.VolunteerType;
import org.example.service.TaskService;
import org.example.service.VolunteerService;
import org.example.service.dto.TaskDto;
import org.example.service.dto.VolunteerDto;
import org.example.web.form.VolunteerForm;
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

@Controller
@RequestMapping("/volunteers")
public class VolunteerPageController {

    private final VolunteerService volunteerService;
    private final TaskService taskService;

    public VolunteerPageController(VolunteerService volunteerService, TaskService taskService) {
        this.volunteerService = volunteerService;
        this.taskService = taskService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer deleted,
            Model model
    ) {
        List<VolunteerDto> volunteers = (keyword != null && !keyword.isBlank())
                ? volunteerService.search(keyword)
                : volunteerService.list(sort);

        model.addAttribute("volunteers", volunteers);
        model.addAttribute("sort", sort);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("deletedCount", deleted);
        model.addAttribute("activePage", "volunteers");
        return "volunteers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new VolunteerForm());
        model.addAttribute("types", VolunteerType.values());
        model.addAttribute("mode", "create");
        model.addAttribute("activePage", "volunteers");
        return "volunteers/form";
    }

    @PostMapping
    public String create(
            @ModelAttribute("form") VolunteerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors() || missingRequired(form, true)) {
            model.addAttribute("error", true);
            model.addAttribute("types", VolunteerType.values());
            model.addAttribute("mode", "create");
            model.addAttribute("activePage", "volunteers");
            return "volunteers/form";
        }

        try {
            volunteerService.create(toDto(form.getVolunteerId(), form));
            redirectAttributes.addAttribute("status", "created");
            return "redirect:/volunteers";
        } catch (RuntimeException ex) {
            model.addAttribute("error", true);
            model.addAttribute("types", VolunteerType.values());
            model.addAttribute("mode", "create");
            model.addAttribute("activePage", "volunteers");
            return "volunteers/form";
        }
    }

    @GetMapping("/{id}")
    public String details(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            Model model
    ) {
        VolunteerDto volunteer = volunteerService.get(id);
        List<TaskDto> tasks = taskService.list().stream()
                .filter(task -> id.equals(task.assignedVolunteerId()))
                .toList();

        model.addAttribute("volunteer", volunteer);
        model.addAttribute("tasks", tasks);
        model.addAttribute("status", status);
        model.addAttribute("activePage", "volunteers");
        return "volunteers/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        VolunteerDto volunteer = volunteerService.get(id);
        model.addAttribute("form", toForm(volunteer));
        model.addAttribute("types", VolunteerType.values());
        model.addAttribute("mode", "edit");
        model.addAttribute("activePage", "volunteers");
        return "volunteers/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable String id,
            @ModelAttribute("form") VolunteerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors() || missingRequired(form, false)) {
            model.addAttribute("error", true);
            model.addAttribute("types", VolunteerType.values());
            model.addAttribute("mode", "edit");
            model.addAttribute("activePage", "volunteers");
            return "volunteers/form";
        }

        try {
            volunteerService.update(id, toDto(id, form));
            redirectAttributes.addAttribute("status", "updated");
            return "redirect:/volunteers/" + id;
        } catch (RuntimeException ex) {
            model.addAttribute("error", true);
            model.addAttribute("types", VolunteerType.values());
            model.addAttribute("mode", "edit");
            model.addAttribute("activePage", "volunteers");
            return "volunteers/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            volunteerService.delete(id);
            redirectAttributes.addAttribute("status", "deleted");
        } catch (RuntimeException ex) {
            redirectAttributes.addAttribute("status", "error");
        }
        return "redirect:/volunteers";
    }

    @PostMapping("/delete-by-condition")
    public String deleteByCondition(
            @RequestParam String type,
            @RequestParam String value,
            RedirectAttributes redirectAttributes
    ) {
        try {
            int deleted = volunteerService.deleteByCondition(type, value);
            redirectAttributes.addAttribute("status", "bulk");
            redirectAttributes.addAttribute("deleted", deleted);
        } catch (RuntimeException ex) {
            redirectAttributes.addAttribute("status", "error");
        }
        return "redirect:/volunteers";
    }

    private VolunteerForm toForm(VolunteerDto dto) {
        VolunteerForm form = new VolunteerForm();
        form.setVolunteerId(dto.volunteerId());
        form.setFullName(dto.fullName());
        form.setAge(dto.age());
        form.setContactInfo(dto.contactInfo());
        form.setExperienceLevel(dto.experienceLevel());
        form.setVolunteerType(dto.volunteerType());
        form.setAvailableDays(FormUtils.joinList(dto.availableDays()));
        form.setLanguagesSpoken(FormUtils.joinList(dto.languagesSpoken()));
        form.setTargetGroups(FormUtils.joinList(dto.targetGroups()));
        form.setCertification(dto.certification());
        form.setSpecialization(dto.specialization());
        form.setVehicleType(dto.vehicleType());
        form.setMaxWeight(dto.maxWeight());
        return form;
    }

    private VolunteerDto toDto(String id, VolunteerForm form) {
        return new VolunteerDto(
                id,
                form.getFullName(),
                form.getAge(),
                form.getContactInfo(),
                form.getExperienceLevel(),
                form.getVolunteerType(),
                FormUtils.splitList(form.getAvailableDays()),
                FormUtils.splitList(form.getLanguagesSpoken()),
                FormUtils.splitList(form.getTargetGroups()),
                form.getCertification(),
                form.getSpecialization(),
                form.getVehicleType(),
                form.getMaxWeight()
        );
    }

    private boolean missingRequired(VolunteerForm form, boolean requireId) {
        if (requireId && isBlank(form.getVolunteerId())) {
            return true;
        }
        if (isBlank(form.getFullName())) {
            return true;
        }
        return form.getVolunteerType() == null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
