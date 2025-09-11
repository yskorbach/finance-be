package com.finance.finance_be.auth;

import com.finance.finance_be.auth.dto.AuthRequest;
import com.finance.finance_be.auth.dto.AuthResponse;
import com.finance.finance_be.auth.dto.RegisterRequest;
import com.finance.finance_be.auth.model.AppUser;
import com.finance.finance_be.auth.model.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Auth", description = "User registration and login")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(AppUserRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
    }

    @Operation(
            summary = "Register a new user",
            description = "Creates a user account and returns a JWT access token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = RegisterRequest.class),
                            examples = @ExampleObject(name = "example", value = """
                    {
                      "email": "user@example.com",
                      "password": "StrongPass123!"
                    }
                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "User created, token returned",
                            content = @Content(schema = @Schema(implementation = AuthResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Email already in use",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        final String email = normalize(req.email());

        if (repo.existsByEmail(email)) {
            throw conflict("Email already in use");
        }

        var user = new AppUser();
        user.setEmail(email);
        user.setPassword(encoder.encode(req.password()));
        user.setRole(Role.USER);
        user.setEnabled(true);

        user = repo.save(user);

        var body = toAuthResponse(user);
        return ResponseEntity
                .created(URI.create("/api/users/" + user.getId()))
                .header(HttpHeaders.LOCATION, "/api/users/" + user.getId())
                .body(body);
    }

    @Operation(
            summary = "Login",
            description = "Validates credentials and returns a JWT access token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = AuthRequest.class),
                            examples = @ExampleObject(name = "example", value = """
                    {
                      "email": "test@test.com",
                      "password": "test"
                    }
                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Authenticated",
                            content = @Content(schema = @Schema(implementation = AuthResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
            }
    )
    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        final String email = normalize(req.email());

        var user = repo.findByEmail(email).orElseThrow(() ->
                unauthorized("Invalid credentials"));

        if (!user.isEnabled() || !encoder.matches(req.password(), user.getPassword())) {
            throw unauthorized("Invalid credentials");
        }

        return ResponseEntity.ok(toAuthResponse(user));
    }

    private AuthResponse toAuthResponse(AppUser u) {
        String token = jwt.generateToken(u.getId(), u.getEmail(), u.getRole().name());
        return new AuthResponse(token, u.getId(), u.getEmail(), u.getRole().name());
    }

    private static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private static ErrorResponseException unauthorized(String message) {
        var pd = ProblemDetail.forStatus(401);
        pd.setTitle("Unauthorized");
        pd.setDetail(message);
        return new ErrorResponseException(HttpStatus.UNAUTHORIZED, pd, null);
    }

    private static ErrorResponseException conflict(String message) {
        var pd = ProblemDetail.forStatus(409);
        pd.setTitle("Conflict");
        pd.setDetail(message);
        return new ErrorResponseException(HttpStatus.CONFLICT, pd, null);
    }

}