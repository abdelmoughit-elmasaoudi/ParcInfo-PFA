package com.parc.informatique.repository;

import com.parc.informatique.model.HistoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoryLogRepository extends JpaRepository<HistoryLog, Long> {
    List<HistoryLog> findByEquipmentIdOrderByActionDateDesc(Long equipmentId);
    List<HistoryLog> findAllByOrderByActionDateDesc(Pageable pageable);
    List<HistoryLog> findByActionContainingIgnoreCase(String action);
}
