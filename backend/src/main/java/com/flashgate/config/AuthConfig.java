package com.flashgate.config;

import com.flashgate.application.port.in.AuthUseCase;
import com.flashgate.application.port.out.PasswordEncoderPort;
import com.flashgate.application.port.out.TokenProviderPort;
import com.flashgate.application.port.out.UserRepositoryPort;
import com.flashgate.application.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires authentication application services to their outbound ports.
 */
@Configuration
public class AuthConfig {

    @Bean
    public AuthUseCase authUseCase(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenProviderPort tokenProvider
    ) {
        return new AuthService(userRepository, passwordEncoder, tokenProvider);
    }
}

