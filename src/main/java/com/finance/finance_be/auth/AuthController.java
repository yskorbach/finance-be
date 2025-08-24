package com.finance.finance_be.auth;

import com.finance.finance_be.auth.dto.AuthRequest;
import com.finance.finance_be.auth.dto.AuthResponse;
import com.finance.finance_be.auth.dto.RegisterRequest;
import com.finance.finance_be.auth.model.AppUser;
import com.finance.finance_be.auth.model.Role;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(AppUserRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        if (repo.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }
        AppUser u = new AppUser();
        u.setEmail(req.email());
        u.setPassword(encoder.encode(req.password()));
        u.setRole(Role.USER);
        u = repo.save(u);

        String token = jwt.generateToken(u.getId(), u.getEmail(), u.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, u.getId(), u.getEmail(), u.getRole().name()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        var u = repo.findByEmail(req.email()).orElse(null);
        if (u == null || !u.isEnabled() || !encoder.matches(req.password(), u.getPassword())) {
            return ResponseEntity.status(401).build();
        }
        String token = jwt.generateToken(u.getId(), u.getEmail(), u.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, u.getId(), u.getEmail(), u.getRole().name()));
    }
}