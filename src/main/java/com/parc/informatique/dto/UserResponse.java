package com.parc.informatique.dto;
import lombok.*;

@Data @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private Boolean status;
    private String role;
    private Long roleId;
}
