package com.example.internshipmanagement.dto.request;

import com.example.internshipmanagement.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateRoleRequest {

    @NotNull(message = "Vai trò không được để trống")
    private Role role;
}