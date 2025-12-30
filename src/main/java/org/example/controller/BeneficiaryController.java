package org.example.controller;

import org.example.service.BeneficiaryService;
import org.example.service.dto.BeneficiaryDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API для работы с подопечными (Beneficiary): создание, просмотр, изменение, удаление. */
@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    /** Бизнес-логика по подопечным. */
    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    /** Создать подопечного. */
    @PostMapping
    public BeneficiaryDto create(@RequestBody BeneficiaryDto dto) {
        return beneficiaryService.create(dto);
    }

    /** Получить подопечного по id. */
    @GetMapping("/{id}")
    public BeneficiaryDto get(@PathVariable String id) {
        return beneficiaryService.get(id);
    }

    /** Список всех подопечных. */
    @GetMapping
    public List<BeneficiaryDto> list() {
        return beneficiaryService.list();
    }

    /** Обновить подопечного по id (в т.ч. можно менять закреплённого волонтёра). */
    @PutMapping("/{id}")
    public BeneficiaryDto update(@PathVariable String id, @RequestBody BeneficiaryDto dto) {
        return beneficiaryService.update(id, dto);
    }

    /** Удалить подопечного по id. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        beneficiaryService.delete(id);
    }
}
