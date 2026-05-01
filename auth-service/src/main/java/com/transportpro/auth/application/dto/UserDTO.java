package com.transportpro.auth.application.dto;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserStatus;
import java.time.Instant;

public record UserDTO(
    String     id,
    String     email,
    Role       role,
    UserStatus status,
    Instant    createdAt,
    Instant    lastModifiedAt
) {}
