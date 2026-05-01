package com.transportpro.auth.application.usecase;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.application.mapper.UserMapper;
import com.transportpro.auth.domain.exception.UserNotFoundException;
import com.transportpro.auth.domain.port.in.UserManagementUseCase;
import com.transportpro.auth.domain.port.out.IdentityProvider;
import com.transportpro.auth.domain.port.out.UserRepository;
import com.transportpro.auth.domain.service.AuthDomainService;
import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserManagementUseCaseImpl implements UserManagementUseCase {

    private final AuthDomainService authDomainService;
    private final UserRepository    userRepository;
    private final IdentityProvider  identityProvider;
    private final UserMapper        userMapper;

    public UserManagementUseCaseImpl(
            AuthDomainService authDomainService,
            UserRepository    userRepository,
            IdentityProvider  identityProvider,
            UserMapper        userMapper
    ) {
        this.authDomainService = authDomainService;
        this.userRepository    = userRepository;
        this.identityProvider  = identityProvider;
        this.userMapper        = userMapper;
    }

    @Override
    @Transactional
    public UserDTO createUser(CreateUserDTO dto) {
        // Récupérer l'id du super admin système pour l'audit
        var systemId = UserId.of("00000000-0000-0000-0000-000000000001");
        var user = authDomainService.createUser(
                Email.of(dto.email()), dto.password(), dto.role(), systemId
        );
        identityProvider.createUser(user.getEmail().value(), dto.password(), user.getRole().name());
        return userMapper.toDto(user);
    }

    @Override
    public UserDTO getUserById(UserId userId) {
        return userRepository.findById(userId)
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        return userRepository.findByEmail(Email.of(email))
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(Email.of(email)));
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public UserDTO updateRole(UserId userId, Role newRole, UserId updatedBy) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.changeRole(newRole, updatedBy);
        var saved = userRepository.save(user);
        identityProvider.updateUserRole(userId.asString(), newRole.name());
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void blockUser(UserId userId, UserId blockedBy) {
        authDomainService.blockUser(userId, blockedBy);
        identityProvider.blockUser(userId.asString());
    }

    @Override
    @Transactional
    public void activateUser(UserId userId, UserId activatedBy) {
        authDomainService.activateUser(userId, activatedBy);
        identityProvider.activateUser(userId.asString());
    }

    @Override
    @Transactional
    public void changePassword(UserId userId, ChangePasswordDTO dto) {
        var systemId = UserId.of("00000000-0000-0000-0000-000000000001");
        authDomainService.changePassword(userId, dto.newPassword(), systemId);
    }

    @Override
    @Transactional
    public void deleteUser(UserId userId, UserId deletedBy) {
        authDomainService.deleteUser(userId, deletedBy);
        identityProvider.deleteUser(userId.asString());
    }
}
