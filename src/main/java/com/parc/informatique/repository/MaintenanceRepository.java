package com.parc.informatique.repository;

import com.parc.informatique.model.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findByStatus(String status);
    List<Maintenance> findByEquipmentId(Long equipmentId);
    /** @deprecated use countByStatusIn instead */
    long countByStatusNot(String status);
    long countByStatusIn(List<String> statuses);
}
