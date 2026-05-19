package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RoomRequest {
    @NotBlank private String name;
    private String location;
}
