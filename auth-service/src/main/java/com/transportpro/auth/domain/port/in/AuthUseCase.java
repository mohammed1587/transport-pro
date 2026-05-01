package com.transportpro.auth.domain.port.in;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;

import java.util.List;

public interface AuthUseCase {
    LoginResponseDTO login(LoginRequestDTO request);
    LoginResponseDTO refreshToken(String refreshToken);
    void logout(String refreshToken);
    boolean validateToken(String accessToken);
}
