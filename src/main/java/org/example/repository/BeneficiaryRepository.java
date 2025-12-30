package org.example.repository;

import org.example.entity.BeneficiaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Репозиторий подопечных: стандартные CRUD-операции. */
public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {}
