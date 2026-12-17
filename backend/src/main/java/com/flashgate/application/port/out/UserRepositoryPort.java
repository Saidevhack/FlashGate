package com.flashgate.application.port.out;

import com.flashgate.domain.auth.User;

import java.util.Optional;

/**
 * Outbound port for persisting and querying {@link User} domain records.
 */
public interface UserRepositoryPort {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    User save(User user);
}

