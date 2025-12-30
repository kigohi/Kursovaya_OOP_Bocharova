package org.example.service;

import org.example.entity.BeneficiaryEntity;
import org.example.service.dto.BeneficiaryDto;
import org.example.util.ListCodec;

/** Маппер подопечных: BeneficiaryEntity <-> BeneficiaryDto. */
public class BeneficiaryMapper {

    /** Entity -> DTO (needs декодируем в список, волонтёра отдаём как id). */
    public BeneficiaryDto toDto(BeneficiaryEntity e) {
        String volunteerId = e.getAssignedVolunteer() != null
                ? e.getAssignedVolunteer().getVolunteerId()
                : null;

        return new BeneficiaryDto(
                e.getBeneficiaryId(),
                e.getFirstName(),
                e.getLastName(),
                e.getAddress(),
                ListCodec.decode(e.getNeeds()),
                volunteerId
        );
    }

    /** DTO -> Entity (needs кодируем строкой; assignedVolunteer ставится в сервисе). */
    public void applyDto(BeneficiaryEntity e, BeneficiaryDto dto) {
        e.setBeneficiaryId(dto.beneficiaryId());
        e.setFirstName(dto.firstName());
        e.setLastName(dto.lastName());
        e.setAddress(dto.address());
        e.setNeeds(ListCodec.encode(dto.needs()));
    }
}
