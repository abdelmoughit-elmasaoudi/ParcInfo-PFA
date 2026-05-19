package com.parc.informatique.service;

import com.parc.informatique.dto.DashboardStats;
import com.parc.informatique.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final UserRepository userRepository;

    public DashboardStats getStats() {
        long total = equipmentRepository.count();
        long available = equipmentRepository.countByStatus("AVAILABLE");
        long assigned = equipmentRepository.countByStatus("ASSIGNED");
        long maintenance = equipmentRepository.countByStatus("MAINTENANCE");
        long outOfService = equipmentRepository.countByStatus("OUT_OF_SERVICE");
        // Only OPEN and IN_PROGRESS count as "open" maintenances (not RESOLVED or OUT_OF_SERVICE)
        long openMaintenances = maintenanceRepository.countByStatusIn(List.of("OPEN", "IN_PROGRESS"));
        long totalUsers = userRepository.count();

        return new DashboardStats(total, available, assigned, maintenance,
                outOfService, openMaintenances, totalUsers);
    }
}
