package com.transportpro.auth.infrastructure.in.web.controller;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.domain.port.in.UserManagementUseCase;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Gestion des utilisateurs")
public class UserController {

    private final UserManagementUseCase userManagementUseCase;

    public UserController(UserManagementUseCase userManagementUseCase) {
        this.userManagementUseCase = userManagementUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Créer un utilisateur")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userManagementUseCase.createUser(dto));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Liste tous les utilisateurs")
    public ResponseEntity<List<UserDTO>> getAll() {
        return ResponseEntity.ok(userManagementUseCase.getAllUsers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MANAGER')")
    @Operation(summary = "Récupérer un utilisateur par ID")
    public ResponseEntity<UserDTO> getById(@PathVariable String id) {
        return ResponseEntity.ok(userManagementUseCase.getUserById(UserId.of(id)));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Modifier le rôle")
    public ResponseEntity<UserDTO> updateRole(
            @PathVariable String id,
            @RequestParam Role role,
            @AuthenticationPrincipal Jwt jwt
    ) {
        var updatedBy = UserId.of(jwt.getSubject());
        return ResponseEntity.ok(userManagementUseCase.updateRole(UserId.of(id), role, updatedBy));
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Bloquer un utilisateur")
    public ResponseEntity<Void> block(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        userManagementUseCase.blockUser(UserId.of(id), UserId.of(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Activer un utilisateur")
    public ResponseEntity<Void> activate(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        userManagementUseCase.activateUser(UserId.of(id), UserId.of(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("hasRole('SUPER_ADMIN') or #id == authentication.name")
    @Operation(summary = "Changer le mot de passe")
    public ResponseEntity<Void> changePassword(
            @PathVariable String id,
            @Valid @RequestBody ChangePasswordDTO dto
    ) {
        userManagementUseCase.changePassword(UserId.of(id), dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Supprimer un utilisateur (RGPD)")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        userManagementUseCase.deleteUser(UserId.of(id), UserId.of(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }
}
