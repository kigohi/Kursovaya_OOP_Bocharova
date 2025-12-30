package org.example.stream;

import java.util.List;

public record Task(
        String taskId,
        String description,
        List<String> requiredSkills,
        int duration,
        String assignedVolunteerId
) {
    public Task {
        requiredSkills = requiredSkills == null ? List.of() : List.copyOf(requiredSkills);
    }
}

