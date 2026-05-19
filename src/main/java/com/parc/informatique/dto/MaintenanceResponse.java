package com.parc.informatique.dto;
import lombok.*;
import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class MaintenanceResponse {
    private Long id;
    private String problem;
    private String solution;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Long equipmentId;
    private String equipmentCode;
    private Long technicianId;
    private String technicianName;
}
