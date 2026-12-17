package com.flashgate.application.port.in;

import com.flashgate.domain.auth.User;

/**
 * Inbound port defining authentication use cases (signup and login).
 */
public interface AuthUseCase {

    AuthResult signup(SignupCommand command);

    AuthResult login(LoginCommand command);

    record SignupCommand(String name, String email, String password) {}

    record LoginCommand(String email, String password) {}

    record AuthResult(String token, User user) {}
}

