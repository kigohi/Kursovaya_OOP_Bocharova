package org.example.service;

import org.example.service.dto.BeneficiaryDto;

import java.util.List;

public interface BeneficiaryService {
    BeneficiaryDto create(BeneficiaryDto dto);
    BeneficiaryDto get(String id);
    List<BeneficiaryDto> list();
    BeneficiaryDto update(String id, BeneficiaryDto dto);
    void delete(String id);
}
