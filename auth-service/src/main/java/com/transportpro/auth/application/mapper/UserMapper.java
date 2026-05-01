package com.transportpro.auth.application.mapper;

import com.transportpro.auth.application.dto.UserDTO;
import com.transportpro.auth.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper MapStruct — User domain ↔ UserDTO
 * Généré automatiquement à la compilation.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id",             expression = "java(user.getId().asString())")
    @Mapping(target = "email",          expression = "java(user.getEmail().value())")
    @Mapping(target = "role",           source = "role")
    @Mapping(target = "status",         source = "status")
    @Mapping(target = "createdAt",      expression = "java(user.getAuditInfo().createdAt())")
    @Mapping(target = "lastModifiedAt", expression = "java(user.getAuditInfo().lastModifiedAt())")
    UserDTO toDto(User user);
}
