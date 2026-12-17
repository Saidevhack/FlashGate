package com.flashgate.application.port.out;

import com.flashgate.domain.auth.User;

/**
 * Outbound port for generating stateless authentication tokens.
 */
public interface TokenProviderPort {
    String generateToken(User user);
}

