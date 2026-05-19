package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class EquipmentRequest {
    @NotBlank private String inventoryCode;
    private String serialNumber;
    private String brand;
    private String model;
    private LocalDate purchaseDate;
    private LocalDate warrantyDate;
    private String status;
    private String conditionState;
    private String comment;
    private Long categoryId;
    private Long supplierId;
}
