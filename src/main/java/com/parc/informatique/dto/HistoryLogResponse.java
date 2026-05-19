package com.parc.informatique.dto;
import lombok.*;
import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class HistoryLogResponse {
    private Long id;
    private String action;
    private LocalDate actionDate;
    private String details;
    private Long equipmentId;
    private String equipmentCode;
    private Long performedById;
    private String performedByName;
}
