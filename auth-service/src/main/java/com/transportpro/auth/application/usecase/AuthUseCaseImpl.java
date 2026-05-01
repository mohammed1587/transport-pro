package com.transportpro.auth.application.usecase;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.application.mapper.UserMapper;
import com.transportpro.auth.domain.port.in.AuthUseCase;
import com.transportpro.auth.domain.port.out.IdentityProvider;
import com.transportpro.auth.domain.service.AuthDomainService;
import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.TokenValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthUseCaseImpl implements AuthUseCase {

    private final AuthDomainService authDomainService;
    private final IdentityProvider  identityProvider;
    private final UserMapper        userMapper;

    public AuthUseCaseImpl(
            AuthDomainService authDomainService,
            IdentityProvider  identityProvider,
            UserMapper        userMapper
    ) {
        this.authDomainService = authDomainService;
        this.identityProvider  = identityProvider;
        this.userMapper        = userMapper;
    }

    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {
        var result      = authDomainService.authenticate(Email.of(request.email()), request.password());
        var accessToken = identityProvider.generateAccessToken(
                result.user().getEmail().value(),
                result.user().getRole().name()
        );
        return LoginResponseDTO.of(
                accessToken,
                result.refreshToken().getTokenValue().value(),
                userMapper.toDto(result.user())
        );
    }

    @Override
    @Transactional
    public LoginResponseDTO refreshToken(String refreshToken) {
        var result      = authDomainService.refreshToken(TokenValue.of(refreshToken));
        var accessToken = identityProvider.generateAccessToken(
                result.user().getEmail().value(),
                result.user().getRole().name()
        );
        return LoginResponseDTO.of(
                accessToken,
                result.refreshToken().getTokenValue().value(),
                userMapper.toDto(result.user())
        );
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        authDomainService.logout(TokenValue.of(refreshToken));
    }

    @Override
    public boolean validateToken(String accessToken) {
        return identityProvider.validateToken(accessToken);
    }
}
