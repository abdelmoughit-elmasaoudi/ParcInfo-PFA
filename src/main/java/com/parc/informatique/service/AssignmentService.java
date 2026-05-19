package com.parc.informatique.service;

import com.parc.informatique.dto.*;
import com.parc.informatique.exception.ResourceNotFoundException;
import com.parc.informatique.model.*;
import com.parc.informatique.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final RoomRepository roomRepository;
    private final HistoryLogService historyLogService;

    public List<AssignmentResponse> findAll() {
        return assignmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<AssignmentResponse> findByStatus(String status) {
        return assignmentRepository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    public AssignmentResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public AssignmentResponse create(AssignmentRequest req, Long performedById) {
        Equipment equipment = equipmentRepository.findById(req.getEquipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment", req.getEquipmentId()));

        if (!"AVAILABLE".equals(equipment.getStatus())) {
            throw new IllegalStateException("Equipment is not available (current status: " + equipment.getStatus() + ")");
        }

        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", req.getUserId()));

        Assignment assignment = Assignment.builder()
                .assignedDate(req.getAssignedDate())
                .status("ACTIVE")
                .observation(req.getObservation())
                .equipment(equipment)
                .user(user)
                .build();

        if (req.getServiceId() != null) {
            assignment.setService(serviceRepository.findById(req.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", req.getServiceId())));
        }
        if (req.getRoomId() != null) {
            assignment.setRoom(roomRepository.findById(req.getRoomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room", req.getRoomId())));
        }

        // Update equipment status
        equipment.setStatus("ASSIGNED");
        equipmentRepository.save(equipment);

        Assignment saved = assignmentRepository.save(assignment);

        // Log
        User performer = (performedById != null) ? userRepository.findById(performedById).orElse(null) : null;
        historyLogService.log("AFFECTATION", equipment, performer,
                "Affecté à " + user.getFullName());

        return toResponse(saved);
    }

    @Transactional
    public AssignmentResponse returnEquipment(Long assignmentId, Long performedById) {
        Assignment assignment = getOrThrow(assignmentId);

        if (!"ACTIVE".equals(assignment.getStatus())) {
            throw new IllegalStateException("Assignment is not active");
        }

        assignment.setStatus("RETURNED");
        assignment.setReturnDate(LocalDate.now());
        assignmentRepository.save(assignment);

        // Free the equipment
        Equipment equipment = assignment.getEquipment();
        equipment.setStatus("AVAILABLE");
        equipmentRepository.save(equipment);

        // Log
        User performer = (performedById != null) ? userRepository.findById(performedById).orElse(null) : null;
        historyLogService.log("RESTITUTION", equipment, performer,
                "Restitué par " + assignment.getUser().getFullName());

        return toResponse(assignment);
    }

    @Transactional
    public void delete(Long id) {
        Assignment a = getOrThrow(id);
        // If active, free the equipment first
        if ("ACTIVE".equals(a.getStatus())) {
            Equipment eq = a.getEquipment();
            eq.setStatus("AVAILABLE");
            equipmentRepository.save(eq);
        }
        assignmentRepository.delete(a);
    }

    // ── helpers ──────────────────────────────────────────────

    private Assignment getOrThrow(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", id));
    }

    public AssignmentResponse toResponse(Assignment a) {
        return AssignmentResponse.builder()
                .id(a.getId())
                .assignedDate(a.getAssignedDate())
                .returnDate(a.getReturnDate())
                .status(a.getStatus())
                .observation(a.getObservation())
                .equipmentId(a.getEquipment().getId())
                .equipmentCode(a.getEquipment().getInventoryCode())
                .userId(a.getUser().getId())
                .userName(a.getUser().getFullName())
                .serviceId(a.getService() != null ? a.getService().getId() : null)
                .serviceName(a.getService() != null ? a.getService().getName() : null)
                .roomId(a.getRoom() != null ? a.getRoom().getId() : null)
                .roomName(a.getRoom() != null ? a.getRoom().getName() : null)
                .build();
    }
}
