package org.example.stream;

import java.util.List;

public record Volunteer(
        String volunteerId,
        String name,
        int age,
        List<String> skills
) {
    public Volunteer {
        skills = skills == null ? List.of() : List.copyOf(skills);
    }
}

