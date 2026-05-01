package com.transportpro.auth.application.dto;
import com.transportpro.auth.domain.valueobject.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserDTO(
    @NotBlank @Email String email,
    @NotBlank        String password,
    @NotNull         Role   role
) {}
