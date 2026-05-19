package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AssignmentRequest {
    @NotNull private Long equipmentId;
    @NotNull private Long userId;
    private Long serviceId;
    private Long roomId;
    @NotNull private LocalDate assignedDate;
    private String observation;
}
