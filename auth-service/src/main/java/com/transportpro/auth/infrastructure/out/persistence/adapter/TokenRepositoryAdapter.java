package com.transportpro.auth.infrastructure.out.persistence.adapter;

import com.transportpro.auth.domain.model.RefreshToken;
import com.transportpro.auth.domain.port.out.TokenRepository;
import com.transportpro.auth.domain.valueobject.TokenValue;
import com.transportpro.auth.domain.valueobject.UserId;
import com.transportpro.auth.infrastructure.out.persistence.entity.RefreshTokenJpaEntity;
import com.transportpro.auth.infrastructure.out.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
public class TokenRepositoryAdapter implements TokenRepository {

    private final RefreshTokenJpaRepository jpaRepo;

    public TokenRepositoryAdapter(RefreshTokenJpaRepository jpaRepo) { this.jpaRepo = jpaRepo; }

    @Override
    public RefreshToken save(RefreshToken t) {
        var e = new RefreshTokenJpaEntity();
        e.setId(t.getId());
        e.setUserId(t.getUserId().value());
        e.setTokenValue(t.getTokenValue().value());
        e.setExpiresAt(t.getExpiresAt());
        e.setRevoked(t.isRevoked());
        e.setCreatedAt(t.getCreatedAt() != null ? t.getCreatedAt() : Instant.now());
        e.setRevokedAt(t.getRevokedAt());
        return toDomain(jpaRepo.save(e));
    }

    @Override
    public Optional<RefreshToken> findByTokenValue(TokenValue value) {
        return jpaRepo.findByTokenValue(value.value()).map(this::toDomain);
    }

    @Override
    public void revokeAllByUserId(UserId userId) { jpaRepo.revokeAllByUserId(userId.value()); }

    @Override
    public void deleteExpiredTokens() { jpaRepo.deleteExpired(); }

    private RefreshToken toDomain(RefreshTokenJpaEntity e) {
        return RefreshToken.reconstitute(
            e.getId(), UserId.of(e.getUserId()),
            TokenValue.of(e.getTokenValue()),
            e.getExpiresAt(), e.isRevoked(),
            e.getCreatedAt(), e.getRevokedAt()
        );
    }
}
