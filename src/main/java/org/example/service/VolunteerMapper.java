package org.example.service;

import org.example.entity.VolunteerEntity;
import org.example.service.dto.VolunteerDto;
import org.example.util.ListCodec;

public class VolunteerMapper {

    public VolunteerDto toDto(VolunteerEntity e) {
        return new VolunteerDto(
                e.getVolunteerId(),
                e.getFullName(),
                e.getAge(),
                e.getContactInfo(),
                e.getExperienceLevel(),
                e.getVolunteerType(),
                ListCodec.decode(e.getAvailableDays()),
                ListCodec.decode(e.getLanguagesSpoken()),
                ListCodec.decode(e.getTargetGroups()),
                e.getCertification() != null && e.getCertification() == 1,
                e.getSpecialization(),
                e.getVehicleType(),
                e.getMaxWeight()
        );
    }

    public void applyDto(VolunteerEntity e, VolunteerDto dto) {
        // Тут именно “переписываем поля”, чтобы PUT работал предсказуемо.
        e.setVolunteerId(dto.volunteerId());
        e.setFullName(dto.fullName());
        e.setAge(dto.age());
        e.setContactInfo(dto.contactInfo());
        e.setExperienceLevel(dto.experienceLevel());
        e.setVolunteerType(dto.volunteerType());

        e.setAvailableDays(ListCodec.encode(dto.availableDays()));
        e.setLanguagesSpoken(ListCodec.encode(dto.languagesSpoken()));
        e.setTargetGroups(ListCodec.encode(dto.targetGroups()));

        // medical
        e.setCertification(dto.certification() != null && dto.certification() ? 1 : 0);
        e.setSpecialization(dto.specialization());

        // delivery
        e.setVehicleType(dto.vehicleType());
        e.setMaxWeight(dto.maxWeight());
    }
}
