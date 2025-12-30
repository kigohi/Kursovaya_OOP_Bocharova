//обращение к бд мы создаем для переноса данных из бд для работы с ними
package org.example.service.dto;

import java.util.List;
//не надо подпимывать конструктор и геттеры сеттеры
public record TaskDto(
        String taskId,
        String description,
        int durationH,
        List<String> requiredSkills,
        String assignedVolunteerId // null если не назначена
) {}
