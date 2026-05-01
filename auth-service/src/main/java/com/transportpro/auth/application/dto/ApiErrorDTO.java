package com.transportpro.auth.application.dto;
import java.time.Instant;

public record ApiErrorDTO(
    String  errorCode,
    String  message,
    int     status,
    Instant timestamp,
    String  path
) {
    public static ApiErrorDTO of(String code, String msg, int status, String path) {
        return new ApiErrorDTO(code, msg, status, Instant.now(), path);
    }
}
