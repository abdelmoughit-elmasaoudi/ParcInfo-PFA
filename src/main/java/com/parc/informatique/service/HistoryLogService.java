package com.parc.informatique.service;

import com.parc.informatique.dto.HistoryLogResponse;
import com.parc.informatique.model.*;
import com.parc.informatique.repository.HistoryLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoryLogService {

    private final HistoryLogRepository historyLogRepository;

    @Transactional
    public void log(String action, Equipment equipment, User performedBy, String details) {
        HistoryLog entry = HistoryLog.builder()
                .action(action)
                .actionDate(LocalDate.now())
                .details(details)
                .equipment(equipment)
                .performedBy(performedBy)
                .build();
        historyLogRepository.save(entry);
    }

    public List<HistoryLogResponse> findAll() {
        return historyLogRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<HistoryLogResponse> findRecent(int limit) {
        return historyLogRepository
                .findAllByOrderByActionDateDesc(PageRequest.of(0, limit))
                .stream().map(this::toResponse).toList();
    }

    public List<HistoryLogResponse> findByEquipment(Long equipmentId) {
        return historyLogRepository.findByEquipmentIdOrderByActionDateDesc(equipmentId)
                .stream().map(this::toResponse).toList();
    }

    public HistoryLogResponse toResponse(HistoryLog h) {
        return HistoryLogResponse.builder()
                .id(h.getId())
                .action(h.getAction())
                .actionDate(h.getActionDate())
                .details(h.getDetails())
                .equipmentId(h.getEquipment() != null ? h.getEquipment().getId() : null)
                .equipmentCode(h.getEquipment() != null ? h.getEquipment().getInventoryCode() : null)
                .performedById(h.getPerformedBy() != null ? h.getPerformedBy().getId() : null)
                .performedByName(h.getPerformedBy() != null ? h.getPerformedBy().getFullName() : null)
                .build();
    }
}
