package com.transportpro.auth.domain.valueobject;

import java.time.Instant;

/**
 * Value Object — AuditInfo
 * Traçabilité complète : qui a créé, qui a modifié, quand.
 */
public record AuditInfo(
        UserId  createdBy,
        Instant createdAt,
        UserId  lastModifiedBy,
        Instant lastModifiedAt
) {
    public static AuditInfo create(UserId createdBy) {
        var now = Instant.now();
        return new AuditInfo(createdBy, now, createdBy, now);
    }

    public AuditInfo touch(UserId modifiedBy) {
        return new AuditInfo(this.createdBy, this.createdAt, modifiedBy, Instant.now());
    }
}
