package com.flashgate.adapter.out.persistence;

import com.flashgate.adapter.out.persistence.entity.UserJpaEntity;
import com.flashgate.adapter.out.persistence.repository.SpringDataUserRepository;
import com.flashgate.application.port.out.UserRepositoryPort;
import com.flashgate.domain.auth.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Outbound persistence adapter bridging {@link UserRepositoryPort} to Spring Data JPA.
 */
@Repository
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = new UserJpaEntity(
                user.id(),
                user.name(),
                user.email(),
                user.passwordHash(),
                user.createdAt(),
                user.updatedAt()
        );
        return toDomain(repository.save(entity));
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

