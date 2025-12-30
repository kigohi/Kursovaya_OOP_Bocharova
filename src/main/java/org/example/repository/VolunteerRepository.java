package org.example.repository;

import org.example.entity.VolunteerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VolunteerRepository extends JpaRepository<VolunteerEntity, String> {
//понижаем в маленький регистр и ищет только по ключевым словам
    @Query(value = """
        SELECT *
        FROM volunteers v
        WHERE LOWER(v.volunteer_id) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(v.full_name) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.contact_info, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.experience_level, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.volunteer_type, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.specialization, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.vehicle_type, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.available_days, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.languages_spoken, '')) LIKE CONCAT('%', LOWER(:k), '%')
           OR LOWER(COALESCE(v.target_groups, '')) LIKE CONCAT('%', LOWER(:k), '%')
        """, nativeQuery = true)
    List<VolunteerEntity> search(@Param("k") String k);
}
