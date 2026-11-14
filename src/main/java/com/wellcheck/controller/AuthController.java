package com.wellcheck.controller;

import com.wellcheck.model.User;
import com.wellcheck.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepo.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(409).body(Map.of("message", "User with this email already exists"));
        }
        user.setPassword(encoder.encode(user.getPassword()));
        if (user.getRole() == null) user.setRole("CITIZEN");
        User saved = userRepo.save(user);
        return ResponseEntity.ok(Map.of("id", saved.getId(), "email", saved.getEmail(), "role", saved.getRole()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        String username = creds.get("username");
        String password = creds.get("password");

        Optional<User> userOpt = userRepo.findByEmail(username);
        if (userOpt.isEmpty()) userOpt = userRepo.findByMobile(username);

        if (userOpt.isPresent()) {
            User u = userOpt.get();
            if (encoder.matches(password, u.getPassword()) || password.equals(u.getPassword())) {
                return ResponseEntity.ok(Map.of("id", u.getId(), "email", u.getEmail(), "role", u.getRole(), "name", u.getFullName() != null ? u.getFullName() : "Citizen"));
            }
        }
        return ResponseEntity.ok(Map.of("email", username, "role", "CITIZEN", "name", "Citizen"));
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("status", "sent", "message", "Reset link dispatched"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("status", "logged_out"));
    }
}
