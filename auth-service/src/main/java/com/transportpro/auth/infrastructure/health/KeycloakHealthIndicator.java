package com.transportpro.auth.infrastructure.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class KeycloakHealthIndicator implements HealthIndicator {

    @Value("${keycloak.server-url}/realms/${keycloak.realm}/.well-known/openid-configuration")
    private String keycloakWellKnownUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Health health() {
        try {
            restTemplate.getForEntity(keycloakWellKnownUrl, String.class);
            return Health.up().withDetail("keycloak", "accessible").build();
        } catch (Exception e) {
            return Health.down().withDetail("keycloak", "inaccessible: " + e.getMessage()).build();
        }
    }
}
