package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ServiceRequest {
    @NotBlank private String name;
}
