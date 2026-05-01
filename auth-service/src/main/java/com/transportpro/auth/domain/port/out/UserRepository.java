package com.transportpro.auth.domain.port.out;
import com.transportpro.auth.domain.model.User;
import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.UserId;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UserId id);
    Optional<User> findByEmail(Email email);
    boolean existsByEmail(Email email);
    List<User> findAll();
    void deleteById(UserId id);
}
