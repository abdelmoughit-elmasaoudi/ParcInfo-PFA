package com.parc.informatique.service;

import com.parc.informatique.dto.*;
import com.parc.informatique.exception.ResourceNotFoundException;
import com.parc.informatique.model.*;
import com.parc.informatique.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final HistoryLogService historyLogService;

    public List<MaintenanceResponse> findAll() {
        return maintenanceRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<MaintenanceResponse> findByStatus(String status) {
        return maintenanceRepository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    public MaintenanceResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public MaintenanceResponse create(MaintenanceRequest req, Long performedById) {
        Equipment equipment = equipmentRepository.findById(req.getEquipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment", req.getEquipmentId()));

        Maintenance m = Maintenance.builder()
                .problem(req.getProblem())
                .solution(req.getSolution())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .status(req.getStatus() != null ? req.getStatus() : "OPEN")
                .equipment(equipment)
                .build();

        if (req.getTechnicianId() != null) {
            m.setTechnician(userRepository.findById(req.getTechnicianId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getTechnicianId())));
        }

        // Update equipment status to MAINTENANCE
        equipment.setStatus("MAINTENANCE");
        equipmentRepository.save(equipment);

        Maintenance saved = maintenanceRepository.save(m);

        // Log
        User performer = (performedById != null) ? userRepository.findById(performedById).orElse(null) : null;
        historyLogService.log("MAINTENANCE_OUVERTE", equipment, performer,
                "Panne déclarée: " + req.getProblem());

        return toResponse(saved);
    }

    @Transactional
    public MaintenanceResponse update(Long id, MaintenanceRequest req, Long performedById) {
        Maintenance m = getOrThrow(id);
        String previousStatus = m.getStatus();

        m.setProblem(req.getProblem());
        m.setSolution(req.getSolution());
        m.setStartDate(req.getStartDate());
        m.setEndDate(req.getEndDate());

        if (req.getStatus() != null) {
            m.setStatus(req.getStatus());
        }

        if (req.getTechnicianId() != null) {
            m.setTechnician(userRepository.findById(req.getTechnicianId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getTechnicianId())));
        }

        // If resolved → free equipment back to AVAILABLE
        if ("RESOLVED".equals(req.getStatus()) && !"RESOLVED".equals(previousStatus)) {
            Equipment equipment = m.getEquipment();
            equipment.setStatus("AVAILABLE");
            equipmentRepository.save(equipment);

            User performer = (performedById != null) ? userRepository.findById(performedById).orElse(null) : null;
            historyLogService.log("MAINTENANCE_CLOTUREE", equipment, performer,
                    "Résolu: " + req.getSolution());
        }

        // If OUT_OF_SERVICE → mark equipment as well
        if ("OUT_OF_SERVICE".equals(req.getStatus()) && !"OUT_OF_SERVICE".equals(previousStatus)) {
            Equipment equipment = m.getEquipment();
            equipment.setStatus("OUT_OF_SERVICE");
            equipmentRepository.save(equipment);
        }

        return toResponse(maintenanceRepository.save(m));
    }

    @Transactional
    public void delete(Long id) {
        maintenanceRepository.delete(getOrThrow(id));
    }

    // ── helpers ──────────────────────────────────────────────

    private Maintenance getOrThrow(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }

    public MaintenanceResponse toResponse(Maintenance m) {
        return MaintenanceResponse.builder()
                .id(m.getId())
                .problem(m.getProblem())
                .solution(m.getSolution())
                .startDate(m.getStartDate())
                .endDate(m.getEndDate())
                .status(m.getStatus())
                .equipmentId(m.getEquipment().getId())
                .equipmentCode(m.getEquipment().getInventoryCode())
                .technicianId(m.getTechnician() != null ? m.getTechnician().getId() : null)
                .technicianName(m.getTechnician() != null ? m.getTechnician().getFullName() : null)
                .build();
    }
}
