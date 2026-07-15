package com.bookstore.security;

import com.bookstore.security.dto.AuthDtos.AuthResponse;
import com.bookstore.security.dto.AuthDtos.LoginRequest;
import com.bookstore.security.dto.AuthDtos.RegisterRequest;
import io.github.graceman.alicemvc.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Minimal register + login. Login returns a JWT to use as a Bearer token. */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new BusinessException("Username '" + req.username() + "' is taken");
        }
        User user = new User(req.username(), encoder.encode(req.password()), req.roles());
        users.save(user);
        return ResponseEntity.status(201).body(issueToken(user));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        User user = users.findByUsername(req.username())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));
        if (!encoder.matches(req.password(), user.getPassword())) {
            throw new BusinessException("Invalid credentials");
        }
        return ResponseEntity.ok(issueToken(user));
    }

    private AuthResponse issueToken(User user) {
        List<String> roleNames = user.getRoles().stream().map(Enum::name).toList();
        String token = jwtService.generateToken(user.getUsername(), roleNames);
        return new AuthResponse(token, user.getUsername(), user.getRoles());
    }
}
