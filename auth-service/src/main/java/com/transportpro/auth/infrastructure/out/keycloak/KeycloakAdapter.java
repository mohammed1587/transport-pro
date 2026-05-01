package com.transportpro.auth.infrastructure.out.keycloak;

import com.transportpro.auth.domain.port.out.IdentityProvider;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ADAPTER — KeycloakAdapter
 * Implémente le port IdentityProvider via Keycloak Admin Client.
 * Circuit Breaker + Retry pour résilience si Keycloak est indisponible.
 */
@Component
public class KeycloakAdapter implements IdentityProvider {

    private static final Logger log = LoggerFactory.getLogger(KeycloakAdapter.class);

    @Value("${keycloak.server-url}")  private String serverUrl;
    @Value("${keycloak.realm}")       private String realm;
    @Value("${keycloak.client-id}")   private String clientId;
    @Value("${keycloak.client-secret}") private String clientSecret;

    private Keycloak getKeycloakClient() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm("master")
                .clientId("admin-cli")
                .clientSecret(clientSecret)
                .build();
    }

    @Override
    @CircuitBreaker(name = "keycloak", fallbackMethod = "createUserFallback")
    @Retry(name = "keycloak")
    public String createUser(String email, String password, String role) {
        try (var keycloak = getKeycloakClient()) {
            var credential = new CredentialRepresentation();
            credential.setTemporary(false);
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);

            var user = new UserRepresentation();
            user.setEnabled(true);
            user.setEmail(email);
            user.setUsername(email);
            user.setEmailVerified(true);
            user.setCredentials(List.of(credential));
            user.setRealmRoles(List.of(role));

            var response = keycloak.realm(realm).users().create(user);
            var location = response.getHeaderString("Location");
            return location != null ? location.substring(location.lastIndexOf('/') + 1) : null;
        }
    }

    @Override
    @CircuitBreaker(name = "keycloak")
    @Retry(name = "keycloak")
    public void updateUserRole(String keycloakId, String role) {
        try (var keycloak = getKeycloakClient()) {
            var userResource = keycloak.realm(realm).users().get(keycloakId);
            var rep = userResource.toRepresentation();
            rep.setRealmRoles(List.of(role));
            userResource.update(rep);
        }
    }

    @Override
    @CircuitBreaker(name = "keycloak")
    public void blockUser(String keycloakId) {
        try (var keycloak = getKeycloakClient()) {
            var userResource = keycloak.realm(realm).users().get(keycloakId);
            var rep = userResource.toRepresentation();
            rep.setEnabled(false);
            userResource.update(rep);
        }
    }

    @Override
    @CircuitBreaker(name = "keycloak")
    public void activateUser(String keycloakId) {
        try (var keycloak = getKeycloakClient()) {
            var userResource = keycloak.realm(realm).users().get(keycloakId);
            var rep = userResource.toRepresentation();
            rep.setEnabled(true);
            userResource.update(rep);
        }
    }

    @Override
    @CircuitBreaker(name = "keycloak")
    public void deleteUser(String keycloakId) {
        try (var keycloak = getKeycloakClient()) {
            keycloak.realm(realm).users().get(keycloakId).remove();
        }
    }

    @Override
    public boolean validateToken(String accessToken) {
        // La validation est gérée par Spring Security JWT (JWKS)
        // Cette méthode est un fallback pour validation externe
        return accessToken != null && !accessToken.isBlank();
    }

    @Override
    public String generateAccessToken(String email, String role) {
        // En production : déléguer à Keycloak Token endpoint
        // Pour l'instant, Spring Security gère cela via JWT
        return "delegated-to-keycloak";
    }

    // Fallback si Keycloak est indisponible
    public String createUserFallback(String email, String password, String role, Exception ex) {
        log.error("Keycloak indisponible lors de la création de l'utilisateur {}: {}", email, ex.getMessage());
        return "pending-keycloak-sync";
    }
}
