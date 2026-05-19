package com.parc.informatique.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank
    private String fullName;
    @NotBlank @Email
    private String email;
    private String password;
    private Boolean status;
    @NotNull
    private Long roleId;
}
