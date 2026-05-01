package com.transportpro.auth.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Convertit les rôles Keycloak → rôles Spring Security.
 *
 * JWT Keycloak structure :
 * {
 *   "realm_access": {
 *     "roles": ["SUPER_ADMIN", "MANAGER"]
 *   },
 *   "resource_access": {
 *     "auth-service": {
 *       "roles": ["DRIVER"]
 *     }
 *   }
 * }
 *
 * → Spring Security : [ROLE_SUPER_ADMIN, ROLE_MANAGER, ROLE_DRIVER]
 */
@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter defaultConverter =
            new JwtGrantedAuthoritiesConverter();

    @Value("${keycloak.client-id:auth-service}")
    private String clientId;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        var authorities = Stream
                .concat(
                        defaultConverter.convert(jwt).stream(),
                        extractRealmRoles(jwt).stream()
                )
                .collect(Collectors.toSet());

        var principalName = jwt.getClaimAsString("preferred_username");
        return new JwtAuthenticationToken(jwt, authorities, principalName);
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        // 1. Roles depuis realm_access
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null) return List.of();

        var roles = (List<String>) realmAccess.getOrDefault("roles", List.of());

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractResourceRoles(Jwt jwt) {
        // 2. Roles depuis resource_access (spécifiques au client)
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess == null) return Set.of();

        var clientAccess = (Map<String, Object>) resourceAccess.get(clientId);
        if (clientAccess == null) return Set.of();

        var roles = (List<String>) clientAccess.getOrDefault("roles", List.of());

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toSet());
    }
}
