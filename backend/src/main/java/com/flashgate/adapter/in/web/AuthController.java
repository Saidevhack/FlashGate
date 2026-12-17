package com.flashgate.adapter.in.web;

import com.flashgate.application.port.in.AuthUseCase;
import com.flashgate.application.port.in.AuthUseCase.AuthResult;
import com.flashgate.application.port.in.AuthUseCase.LoginCommand;
import com.flashgate.application.port.in.AuthUseCase.SignupCommand;
import com.flashgate.domain.auth.DuplicateEmailException;
import com.flashgate.domain.auth.InvalidCredentialsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Inbound REST adapter exposing {@code /auth/signup} and {@code /auth/login}.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthUseCase authUseCase;

    public AuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        AuthResult result = authUseCase.signup(
                new SignupCommand(request.name(), request.email(), request.password())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthResponse.from(result));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResult result = authUseCase.login(
                new LoginCommand(request.email(), request.password())
        );
        return ResponseEntity.ok(AuthResponse.from(result));
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(DuplicateEmailException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("CONFLICT", ex.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("UNAUTHORIZED", ex.getMessage()));
    }

    public record SignupRequest(String name, String email, String password) {}

    public record LoginRequest(String email, String password) {}

    public record UserDto(Long id, String name, String email) {}

    public record AuthResponse(String token, UserDto user) {
        static AuthResponse from(AuthResult result) {
            var u = result.user();
            return new AuthResponse(result.token(), new UserDto(u.id(), u.name(), u.email()));
        }
    }

    public record ErrorResponse(String error, String message) {}
}

