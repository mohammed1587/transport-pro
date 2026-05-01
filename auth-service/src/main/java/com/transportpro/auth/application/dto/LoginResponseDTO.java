package com.transportpro.auth.application.dto;

public record LoginResponseDTO(
    String  accessToken,
    String  refreshToken,
    String  tokenType,
    long    expiresIn,
    UserDTO user
) {
    public static LoginResponseDTO of(String access, String refresh, UserDTO user) {
        return new LoginResponseDTO(access, refresh, "Bearer", 900L, user);
    }
}
