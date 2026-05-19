package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SupplierRequest {
    @NotBlank private String name;
    private String phone;
    private String email;
    private String address;
}
