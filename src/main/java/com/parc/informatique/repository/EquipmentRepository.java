package com.parc.informatique.repository;

import com.parc.informatique.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByStatus(String status);

    @Query("""
        SELECT e FROM Equipment e
        LEFT JOIN e.category c
        WHERE (:status IS NULL OR e.status = :status)
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:search IS NULL OR LOWER(e.inventoryCode) LIKE LOWER(CONCAT('%',:search,'%'))
               OR LOWER(e.brand) LIKE LOWER(CONCAT('%',:search,'%'))
               OR LOWER(e.model) LIKE LOWER(CONCAT('%',:search,'%'))
               OR LOWER(e.serialNumber) LIKE LOWER(CONCAT('%',:search,'%')))
        ORDER BY e.id DESC
        """)
    List<Equipment> search(@Param("status") String status,
                           @Param("categoryId") Long categoryId,
                           @Param("search") String search);

    long countByStatus(String status);
}
