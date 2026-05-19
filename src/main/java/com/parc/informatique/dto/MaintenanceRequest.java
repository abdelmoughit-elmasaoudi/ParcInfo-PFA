package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class MaintenanceRequest {
    @NotBlank private String problem;
    private String solution;
    @NotNull private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    @NotNull private Long equipmentId;
    private Long technicianId;
}
