package com.transportpro.auth.application.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
    @NotBlank(message = "Email requis")
    @Email(message = "Format email invalide")
    String email,
    @NotBlank(message = "Mot de passe requis")
    String password
) {}
