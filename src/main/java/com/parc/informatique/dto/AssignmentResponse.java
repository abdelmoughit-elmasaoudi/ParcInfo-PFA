package com.parc.informatique.dto;
import lombok.*;
import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class AssignmentResponse {
    private Long id;
    private LocalDate assignedDate;
    private LocalDate returnDate;
    private String status;
    private String observation;
    private Long equipmentId;
    private String equipmentCode;
    private Long userId;
    private String userName;
    private Long serviceId;
    private String serviceName;
    private Long roomId;
    private String roomName;
}
