package com.parc.informatique.dto;
import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class DashboardStats {
    private long totalEquipments;
    private long available;
    private long assigned;
    private long maintenance;
    private long outOfService;
    private long openMaintenances;
    private long totalUsers;
}
