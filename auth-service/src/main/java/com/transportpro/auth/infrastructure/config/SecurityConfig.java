package com.transportpro.auth.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SPRING SECURITY — Configuration complète
 *
 * Stratégie :
 * - Stateless (JWT) — pas de session HTTP
 * - OAuth2 Resource Server — validation JWT via Keycloak JWKS
 * - RBAC via @PreAuthorize sur les méthodes
 * - CSRF désactivé (API REST stateless)
 * - Rate limiting via filtre custom
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig {

    private final JwtAuthConverter       jwtAuthConverter;
    private final ApiRateLimitFilter     rateLimitFilter;
    private final CorrelationIdFilter    correlationIdFilter;
    private final RequestLoggingFilter   requestLoggingFilter;

    public SecurityConfig(
            JwtAuthConverter    jwtAuthConverter,
            ApiRateLimitFilter  rateLimitFilter,
            CorrelationIdFilter correlationIdFilter,
            RequestLoggingFilter requestLoggingFilter
    ) {
        this.jwtAuthConverter    = jwtAuthConverter;
        this.rateLimitFilter     = rateLimitFilter;
        this.correlationIdFilter = correlationIdFilter;
        this.requestLoggingFilter = requestLoggingFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // ── Désactiver CSRF (API REST stateless) ─────────
                .csrf(AbstractHttpConfigurer::disable)

                // ── Session stateless ─────────────────────────────
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── Autorisation des endpoints ────────────────────
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/validate",
                                "/actuator/health",
                                "/actuator/info",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Actuator sécurisé (admin seulement)
                        .requestMatchers("/actuator/**")
                            .hasRole("SUPER_ADMIN")

                        // Tout le reste nécessite authentification
                        .anyRequest().authenticated()
                )

                // ── OAuth2 Resource Server (JWT Keycloak) ─────────
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthConverter)
                        )
                )

                // ── Filtres custom ────────────────────────────────
                .addFilterBefore(correlationIdFilter,  UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(rateLimitFilter,      UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(requestLoggingFilter,  UsernamePasswordAuthenticationFilter.class)

                .build();
    }
}
