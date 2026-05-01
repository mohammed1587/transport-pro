package com.transportpro.auth.domain.port.out;

public interface IdentityProvider {
    String  createUser(String email, String password, String role);
    void    updateUserRole(String keycloakId, String role);
    void    blockUser(String keycloakId);
    void    activateUser(String keycloakId);
    void    deleteUser(String keycloakId);
    boolean validateToken(String accessToken);
    String  generateAccessToken(String email, String role);
}
