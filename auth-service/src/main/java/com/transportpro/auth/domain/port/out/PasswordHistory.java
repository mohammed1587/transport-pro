package com.transportpro.auth.domain.port.out;
import com.transportpro.auth.domain.valueobject.UserId;
import java.util.List;

public interface PasswordHistory {
    void save(UserId userId, String hashedPassword);
    List<String> findRecentHashes(UserId userId, int limit);
    boolean wasPasswordUsed(UserId userId, String plainPassword, int historySize);
}
