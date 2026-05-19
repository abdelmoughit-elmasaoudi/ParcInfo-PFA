package com.parc.informatique.dto;
import lombok.*;
import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class EquipmentResponse {
    private Long id;
    private String inventoryCode;
    private String serialNumber;
    private String brand;
    private String model;
    private LocalDate purchaseDate;
    private LocalDate warrantyDate;
    private String status;
    private String conditionState;
    private String comment;
    private Long categoryId;
    private String categoryName;
    private Long supplierId;
    private String supplierName;
}
