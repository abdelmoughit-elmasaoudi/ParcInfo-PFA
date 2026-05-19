package com.parc.informatique.repository;

import com.parc.informatique.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByStatus(String status);
    List<Assignment> findByEquipmentIdOrderByAssignedDateDesc(Long equipmentId);
    List<Assignment> findByUserIdOrderByAssignedDateDesc(Long userId);
    boolean existsByEquipmentIdAndStatus(Long equipmentId, String status);
}
