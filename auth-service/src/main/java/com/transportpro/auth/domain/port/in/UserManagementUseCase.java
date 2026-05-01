package com.transportpro.auth.domain.port.in;

import com.transportpro.auth.application.dto.*;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;

import java.util.List;

public interface UserManagementUseCase {
    UserDTO createUser(CreateUserDTO dto);
    UserDTO getUserById(UserId userId);
    UserDTO getUserByEmail(String email);
    List<UserDTO> getAllUsers();
    UserDTO updateRole(UserId userId, Role newRole, UserId updatedBy);
    void blockUser(UserId userId, UserId blockedBy);
    void activateUser(UserId userId, UserId activatedBy);
    void changePassword(UserId userId, ChangePasswordDTO dto);
    void deleteUser(UserId userId, UserId deletedBy);
}
