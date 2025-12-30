package org.example.service;

import org.example.entity.BeneficiaryEntity;
import org.example.entity.VolunteerEntity;
import org.example.repository.BeneficiaryRepository;
import org.example.repository.VolunteerRepository;
import org.example.service.dto.BeneficiaryDto;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/** Реализация сервиса подопечных: CRUD + назначение ответственного волонтёра. */
@Service
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final VolunteerRepository volunteerRepository;
    private final BeneficiaryMapper mapper = new BeneficiaryMapper();

    public BeneficiaryServiceImpl(
            BeneficiaryRepository beneficiaryRepository,
            VolunteerRepository volunteerRepository
    ) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.volunteerRepository = volunteerRepository;
    }

    /** Создать подопечного (id уникален). */
    @Override
    public BeneficiaryDto create(BeneficiaryDto dto) {
        if (beneficiaryRepository.existsById(dto.beneficiaryId())) {
            throw new RuntimeException("Beneficiary already exists: " + dto.beneficiaryId());
        }

        BeneficiaryEntity e = new BeneficiaryEntity();
        mapper.applyDto(e, dto);
        applyAssignedVolunteer(e, dto.assignedVolunteerId()); // привязка волонтёра по id (или null)
        return mapper.toDto(beneficiaryRepository.save(e));
    }

    /** Получить подопечного по id. */
    @Override
    public BeneficiaryDto get(String id) {
        BeneficiaryEntity e = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficiary not found: " + id));
        return mapper.toDto(e);
    }

    /** Список подопечных (Stream API: сортировка + map в DTO). */
    @Override
    public List<BeneficiaryDto> list() {
        Comparator<BeneficiaryEntity> cmp = Comparator.comparing(
                BeneficiaryEntity::getBeneficiaryId,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
        );
        return beneficiaryRepository.findAll().stream()
                .sorted(cmp)
                .map(mapper::toDto)
                .toList();
    }

    /** Обновить подопечного (id берём из path). */
    @Override
    public BeneficiaryDto update(String id, BeneficiaryDto dto) {
        BeneficiaryEntity e = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficiary not found: " + id));

        BeneficiaryDto fixed = new BeneficiaryDto(
                id,
                dto.firstName(),
                dto.lastName(),
                dto.address(),
                dto.needs(),
                dto.assignedVolunteerId()
        );

        mapper.applyDto(e, fixed);
        applyAssignedVolunteer(e, fixed.assignedVolunteerId());
        return mapper.toDto(beneficiaryRepository.save(e));
    }

    /** Удалить подопечного по id. */
    @Override
    public void delete(String id) {
        beneficiaryRepository.deleteById(id);
    }

    /** Ставит/снимает закреплённого волонтёра: если id пустой -> null, иначе ищем в БД. */
    private void applyAssignedVolunteer(BeneficiaryEntity e, String volunteerId) {
        if (volunteerId == null || volunteerId.isBlank()) {
            e.setAssignedVolunteer(null);
            return;
        }

        VolunteerEntity volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(() -> new RuntimeException("Volunteer not found: " + volunteerId));
        e.setAssignedVolunteer(volunteer);
    }
}
