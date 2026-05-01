package com.transportpro.auth.infrastructure.out.persistence.adapter;

import com.transportpro.auth.domain.model.User;
import com.transportpro.auth.domain.port.out.UserRepository;
import com.transportpro.auth.domain.valueobject.*;
import com.transportpro.auth.infrastructure.out.persistence.entity.UserJpaEntity;
import com.transportpro.auth.infrastructure.out.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepo;

    public UserRepositoryAdapter(UserJpaRepository jpaRepo) { this.jpaRepo = jpaRepo; }

    @Override public User save(User user) { return toDomain(jpaRepo.save(toEntity(user))); }
    @Override public Optional<User> findById(UserId id) { return jpaRepo.findById(id.value()).map(this::toDomain); }
    @Override public Optional<User> findByEmail(Email email) { return jpaRepo.findByEmail(email.value()).map(this::toDomain); }
    @Override public boolean existsByEmail(Email email) { return jpaRepo.existsByEmail(email.value()); }
    @Override public List<User> findAll() { return jpaRepo.findAll().stream().map(this::toDomain).toList(); }
    @Override public void deleteById(UserId id) { jpaRepo.deleteById(id.value()); }

    private UserJpaEntity toEntity(User u) {
        var e = new UserJpaEntity();
        e.setId(u.getId().value());
        e.setEmail(u.getEmail().value());
        e.setPasswordHash(u.getPassword().hashedValue());
        e.setRole(u.getRole());
        e.setStatus(u.getStatus());
        e.setFailedLoginAttempts(u.getFailedLoginAttempts());
        e.setLockedUntil(u.getLockedUntil());
        return e;
    }

    private User toDomain(UserJpaEntity e) {
        var createdBy  = e.getCreatedBy() != null ? UserId.of(e.getCreatedBy()) : UserId.generate();
        var modifiedBy = e.getLastModifiedBy() != null ? UserId.of(e.getLastModifiedBy()) : createdBy;
        var audit = new AuditInfo(createdBy, e.getCreatedAt(), modifiedBy, e.getUpdatedAt());
        return User.reconstitute(
            UserId.of(e.getId()), Email.of(e.getEmail()),
            Password.fromHash(e.getPasswordHash()), e.getRole(),
            e.getStatus(), e.getFailedLoginAttempts(), e.getLockedUntil(), audit
        );
    }
}
