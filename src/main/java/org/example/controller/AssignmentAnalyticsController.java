package org.example.controller;

import org.example.analytics.AssignmentAnalyticsService;
import org.example.analytics.CountSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST-контроллер аналитики по назначениям (assignments). */
@RestController
@RequestMapping("/api/analytics")
public class AssignmentAnalyticsController {

    /** Сервис, который считает агрегаты по данным из БД. */
    private final AssignmentAnalyticsService analyticsService;

    public AssignmentAnalyticsController(AssignmentAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /** Кол-во назначений по каждому волонтёру. */
    @GetMapping("/volunteers/assignments")
    public CountSummary volunteersByAssignments() {
        return analyticsService.assignmentsByVolunteer();
    }

    /** Кол-во уникальных волонтёров по каждому мероприятию. */
    @GetMapping("/events/volunteers")
    public CountSummary eventsByVolunteers() {
        return analyticsService.volunteersByEvent();
    }

    /** Кол-во уникальных волонтёров по каждой задаче. */
    @GetMapping("/tasks/volunteers")
    public CountSummary tasksByVolunteers() {
        return analyticsService.volunteersByTask();
    }

    /** Кол-во отменённых назначений по каждому волонтёру. */
    @GetMapping("/volunteers/cancelled-assignments")
    public CountSummary volunteersByCancelledAssignments() {
        return analyticsService.cancelledAssignmentsByVolunteer();
    }
}
