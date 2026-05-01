package com.transportpro.auth.domain.port.out;
import com.transportpro.auth.domain.model.RefreshToken;
import com.transportpro.auth.domain.valueobject.TokenValue;
import com.transportpro.auth.domain.valueobject.UserId;
import java.util.Optional;

public interface TokenRepository {
    RefreshToken save(RefreshToken token);
    Optional<RefreshToken> findByTokenValue(TokenValue value);
    void revokeAllByUserId(UserId userId);
    void deleteExpiredTokens();
}
