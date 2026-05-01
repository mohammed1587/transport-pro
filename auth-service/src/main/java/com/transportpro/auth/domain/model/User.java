package com.transportpro.auth.domain.model;

import com.transportpro.auth.domain.event.*;
import com.transportpro.auth.domain.exception.*;
import com.transportpro.auth.domain.valueobject.*;

import java.time.Instant;

/**
 * AGGREGATE ROOT — User
 *
 * Invariants métier :
 * - Un user bloqué ne peut pas se connecter
 * - Blocage automatique après MAX_FAILED_ATTEMPTS tentatives
 * - Pas de setter public — modification via méthodes métier explicites
 * - Factory method obligatoire pour la création
 * - reconstitute() pour la reconstruction depuis la persistence
 */
public class User extends AggregateRoot {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    // ── Identité ─────────────────────────────────────────
    private UserId id;
    private Email email;
    private Password password;
    private Role role;
    private UserStatus status;

    // ── Sécurité ─────────────────────────────────────────
    private int failedLoginAttempts;
    private Instant lockedUntil;

    // ── Audit ────────────────────────────────────────────
    private AuditInfo auditInfo;

    // Constructeur privé
    private User() {}

    // ══════════════════════════════════════════════════════
    // FACTORY METHOD
    // ══════════════════════════════════════════════════════

    public static User create(Email email, Password password, Role role, UserId createdBy) {
        var user = new User();
        user.id         = UserId.generate();
        user.email      = email;
        user.password   = password;
        user.role       = role;
        user.status     = UserStatus.ACTIVE;
        user.failedLoginAttempts = 0;
        user.auditInfo  = AuditInfo.create(createdBy);

        user.registerEvent(new UserCreatedEvent(user.id, user.email, user.role));
        return user;
    }

    /**
     * Reconstitution depuis la persistence — sans déclencher d'événements.
     */
    public static User reconstitute(
            UserId id, Email email, Password password, Role role,
            UserStatus status, int failedLoginAttempts, Instant lockedUntil,
            AuditInfo auditInfo
    ) {
        var user = new User();
        user.id                  = id;
        user.email               = email;
        user.password            = password;
        user.role                = role;
        user.status              = status;
        user.failedLoginAttempts = failedLoginAttempts;
        user.lockedUntil         = lockedUntil;
        user.auditInfo           = auditInfo;
        return user;
    }

    // ══════════════════════════════════════════════════════
    // COMPORTEMENTS MÉTIER
    // ══════════════════════════════════════════════════════

    public void recordSuccessfulLogin() {
        this.failedLoginAttempts = 0;
        this.lockedUntil         = null;
        this.auditInfo           = auditInfo.touch(this.id);
        registerEvent(new UserLoggedInEvent(this.id, this.email));
    }

    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            this.block(this.id);
        }
    }

    public void block(UserId blockedBy) {
        this.status    = UserStatus.BLOCKED;
        this.auditInfo = auditInfo.touch(blockedBy);
        registerEvent(new UserBlockedEvent(this.id, this.email));
    }

    public void activate(UserId activatedBy) {
        this.status              = UserStatus.ACTIVE;
        this.failedLoginAttempts = 0;
        this.lockedUntil         = null;
        this.auditInfo           = auditInfo.touch(activatedBy);
        registerEvent(new UserReactivatedEvent(this.id, this.email));
    }

    public void changePassword(Password newPassword, UserId changedBy) {
        this.password  = newPassword;
        this.auditInfo = auditInfo.touch(changedBy);
        registerEvent(new PasswordChangedEvent(this.id));
    }

    public void changeRole(Role newRole, UserId changedBy) {
        var oldRole    = this.role;
        this.role      = newRole;
        this.auditInfo = auditInfo.touch(changedBy);
        registerEvent(new UserRoleChangedEvent(this.id, oldRole, newRole));
    }

    public void softDelete(UserId deletedBy) {
        this.status    = UserStatus.DELETED;
        this.auditInfo = auditInfo.touch(deletedBy);
        registerEvent(new UserDeletedEvent(this.id, this.email));
    }

    // ══════════════════════════════════════════════════════
    // QUERIES MÉTIER
    // ══════════════════════════════════════════════════════

    public boolean isActive()   { return status == UserStatus.ACTIVE; }
    public boolean isBlocked()  { return status == UserStatus.BLOCKED; }
    public boolean isDeleted()  { return status == UserStatus.DELETED; }

    public boolean canLogin() {
        return isActive() && (lockedUntil == null || Instant.now().isAfter(lockedUntil));
    }

    public boolean hasRole(Role requiredRole) {
        return this.role == requiredRole;
    }

    public boolean passwordMatches(String plainText) {
        return this.password.matches(plainText);
    }

    // ══════════════════════════════════════════════════════
    // GETTERS
    // ══════════════════════════════════════════════════════

    public UserId      getId()                  { return id; }
    public Email       getEmail()               { return email; }
    public Password    getPassword()            { return password; }
    public Role        getRole()                { return role; }
    public UserStatus  getStatus()              { return status; }
    public int         getFailedLoginAttempts() { return failedLoginAttempts; }
    public Instant     getLockedUntil()         { return lockedUntil; }
    public AuditInfo   getAuditInfo()           { return auditInfo; }
}
