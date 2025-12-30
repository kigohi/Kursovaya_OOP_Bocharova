package org.example.web;

import org.example.service.TaskService;
import org.example.service.VolunteerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    private final TaskService taskService;
    private final VolunteerService volunteerService;

    public WebController(TaskService taskService, VolunteerService volunteerService) {
        this.taskService = taskService;
        this.volunteerService = volunteerService;
    }

    @GetMapping({"/", "/index", "/index.html"})
    public String home(Model model) {
        model.addAttribute("volunteerCount", volunteerService.list(null).size());
        model.addAttribute("taskCount", taskService.list().size());
        model.addAttribute("activePage", "home");
        return "index";
    }
}
