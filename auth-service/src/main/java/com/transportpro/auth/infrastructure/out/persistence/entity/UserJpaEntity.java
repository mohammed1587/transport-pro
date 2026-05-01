package com.transportpro.auth.infrastructure.out.persistence.entity;

import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserStatus;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_email",  columnList = "email"),
    @Index(name = "idx_users_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
public class UserJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    UUID id;

    @Column(unique = true, nullable = false, length = 255)
    String email;

    @Column(nullable = false)
    String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    UserStatus status;

    @Column(nullable = false)
    int failedLoginAttempts = 0;

    Instant lockedUntil;

    // Audit JPA
    @CreatedDate   @Column(updatable = false) Instant createdAt;
    @LastModifiedDate                          Instant updatedAt;
    @CreatedBy     @Column(updatable = false, length = 36) String createdBy;
    @LastModifiedBy                            @Column(length = 36) String lastModifiedBy;

    // Getters/Setters
    public UUID getId()                 { return id; }
    public void setId(UUID id)          { this.id = id; }
    public String getEmail()            { return email; }
    public void setEmail(String e)      { this.email = e; }
    public String getPasswordHash()     { return passwordHash; }
    public void setPasswordHash(String p){ this.passwordHash = p; }
    public Role getRole()               { return role; }
    public void setRole(Role r)         { this.role = r; }
    public UserStatus getStatus()       { return status; }
    public void setStatus(UserStatus s) { this.status = s; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int f){ this.failedLoginAttempts = f; }
    public Instant getLockedUntil()     { return lockedUntil; }
    public void setLockedUntil(Instant l){ this.lockedUntil = l; }
    public Instant getCreatedAt()       { return createdAt; }
    public Instant getUpdatedAt()       { return updatedAt; }
    public String getCreatedBy()        { return createdBy; }
    public String getLastModifiedBy()   { return lastModifiedBy; }
}
