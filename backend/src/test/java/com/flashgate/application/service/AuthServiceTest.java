package com.flashgate.application.service;

import com.flashgate.application.port.in.AuthUseCase.AuthResult;
import com.flashgate.application.port.in.AuthUseCase.LoginCommand;
import com.flashgate.application.port.in.AuthUseCase.SignupCommand;
import com.flashgate.application.port.out.PasswordEncoderPort;
import com.flashgate.application.port.out.TokenProviderPort;
import com.flashgate.application.port.out.UserRepositoryPort;
import com.flashgate.domain.auth.DuplicateEmailException;
import com.flashgate.domain.auth.InvalidCredentialsException;
import com.flashgate.domain.auth.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        Map<String, User> store = new HashMap<>();
        AtomicLong seq = new AtomicLong(1);

        UserRepositoryPort repo = new UserRepositoryPort() {
            @Override
            public boolean existsByEmail(String email) {
                return store.containsKey(email);
            }

            @Override
            public Optional<User> findByEmail(String email) {
                return Optional.ofNullable(store.get(email));
            }

            @Override
            public User save(User user) {
                User saved = new User(
                        seq.getAndIncrement(),
                        user.name(),
                        user.email(),
                        user.passwordHash(),
                        user.createdAt(),
                        user.updatedAt()
                );
                store.put(saved.email(), saved);
                return saved;
            }
        };

        PasswordEncoderPort encoder = new PasswordEncoderPort() {
            @Override
            public String encode(String rawPassword) {
                return "hashed_" + rawPassword;
            }

            @Override
            public boolean matches(String rawPassword, String encodedPassword) {
                return ("hashed_" + rawPassword).equals(encodedPassword);
            }
        };

        TokenProviderPort tokenProvider = user -> "jwt_" + user.id();

        authService = new AuthService(repo, encoder, tokenProvider);
    }

    @Test
    void signupCreatesUserAndReturnsToken() {
        AuthResult result = authService.signup(new SignupCommand("Sai", "Sai@Example.com", "secret123"));

        assertEquals("jwt_1", result.token());
        assertEquals(1L, result.user().id());
        assertEquals("sai@example.com", result.user().email());
    }

    @Test
    void signupThrowsOnDuplicateEmail() {
        authService.signup(new SignupCommand("Sai", "sai@example.com", "secret123"));

        assertThrows(
                DuplicateEmailException.class,
                () -> authService.signup(new SignupCommand("Other", "SAI@example.com", "pass1234"))
        );
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        authService.signup(new SignupCommand("Sai", "sai@example.com", "secret123"));

        AuthResult result = authService.login(new LoginCommand("sai@example.com", "secret123"));
        assertEquals("jwt_1", result.token());
    }

    @Test
    void loginThrowsOnInvalidPassword() {
        authService.signup(new SignupCommand("Sai", "sai@example.com", "secret123"));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(new LoginCommand("sai@example.com", "wrong"))
        );
    }
}

