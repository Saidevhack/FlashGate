package com.flashgate.application.service;

import com.flashgate.application.port.in.AuthUseCase;
import com.flashgate.application.port.out.PasswordEncoderPort;
import com.flashgate.application.port.out.TokenProviderPort;
import com.flashgate.application.port.out.UserRepositoryPort;
import com.flashgate.domain.auth.DuplicateEmailException;
import com.flashgate.domain.auth.InvalidCredentialsException;
import com.flashgate.domain.auth.User;

import java.time.Instant;

/**
 * Application service implementing {@link AuthUseCase} without framework dependencies.
 */
public class AuthService implements AuthUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    public AuthService(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenProviderPort tokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Registers a new user after normalizing email and checking uniqueness.
     *
     * @param command signup details (name, email, raw password)
     * @return generated JWT token and saved user
     * @throws DuplicateEmailException if the normalized email is already registered
     */
    @Override
    public AuthResult signup(SignupCommand command) {
        String normalizedEmail = command.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }
 
        Instant now = Instant.now();
        User newUser = new User(
                null,
                command.name().trim(),
                normalizedEmail,
                passwordEncoder.encode(command.password()),
                now,
                now
        );

        User saved = userRepository.save(newUser);
        String token = tokenProvider.generateToken(saved);
        return new AuthResult(token, saved);
    }

    /**
     * Authenticates an existing user by email and password.
     *
     * @param command login credentials (email, raw password)
     * @return generated JWT token and authenticated user
     * @throws InvalidCredentialsException if the email is not found or password does not match
     */
    @Override
    public AuthResult login(LoginCommand command) {
        String normalizedEmail = command.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(command.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = tokenProvider.generateToken(user);
        return new AuthResult(token, user);
    }
}

