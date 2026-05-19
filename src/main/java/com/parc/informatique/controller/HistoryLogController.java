package com.parc.informatique.controller;

import com.parc.informatique.dto.HistoryLogResponse;
import com.parc.informatique.service.HistoryLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class HistoryLogController {

    private final HistoryLogService historyLogService;

    @GetMapping
    public List<HistoryLogResponse> findAll(
            @RequestParam(defaultValue = "100") int limit) {
        return historyLogService.findRecent(limit);
    }

    @GetMapping("/equipment/{equipmentId}")
    public List<HistoryLogResponse> findByEquipment(@PathVariable Long equipmentId) {
        return historyLogService.findByEquipment(equipmentId);
    }
}
