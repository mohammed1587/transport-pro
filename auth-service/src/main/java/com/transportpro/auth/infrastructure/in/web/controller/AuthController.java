package com.transportpro.auth.infrastructure.in.web.controller;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.domain.port.in.AuthUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Endpoints d'authentification")
public class AuthController {

    private final AuthUseCase authUseCase;

    public AuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authUseCase.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renouveler l'access token")
    public ResponseEntity<LoginResponseDTO> refresh(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authUseCase.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion")
    public ResponseEntity<Void> logout(@RequestParam String refreshToken) {
        authUseCase.logout(refreshToken);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate")
    @Operation(summary = "Valider un access token")
    public ResponseEntity<Boolean> validate(@RequestParam String accessToken) {
        return ResponseEntity.ok(authUseCase.validateToken(accessToken));
    }
}
