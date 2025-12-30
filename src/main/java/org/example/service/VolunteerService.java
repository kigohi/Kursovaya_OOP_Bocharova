package org.example.service;

import org.example.service.dto.VolunteerDto;

import java.util.List;

public interface VolunteerService {
    VolunteerDto create(VolunteerDto dto);
    VolunteerDto get(String id);
    List<VolunteerDto> list(String sort);
    List<VolunteerDto> search(String keyword);
    VolunteerDto update(String id, VolunteerDto dto);
    void delete(String id);

    int deleteByCondition(String conditionType, String conditionValue);
}
