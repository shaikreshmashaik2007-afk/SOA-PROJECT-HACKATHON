package com.edupulse.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPasswordHash;
    private final String userUsername;
    private final String userPasswordHash;

    public AuthController(JwtUtil jwtUtil, PasswordEncoder passwordEncoder,
                          @Value("${app.auth.admin.username:admin}") String adminUsername,
                          @Value("${app.auth.admin.password:admin123}") String adminPassword,
                          @Value("${app.auth.user.username:user}") String userUsername,
                          @Value("${app.auth.user.password:user123}") String userPassword) {
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPasswordHash = passwordEncoder.encode(adminPassword);
        this.userUsername = userUsername;
        this.userPasswordHash = passwordEncoder.encode(userPassword);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {

        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }
        String suppliedUsername = request.get("username");
        String suppliedPassword = request.get("password");

        if (suppliedUsername == null || suppliedUsername.isBlank()
                || suppliedPassword == null || suppliedPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }

        String role = null;
        if (adminUsername.equals(suppliedUsername) && passwordEncoder.matches(suppliedPassword, adminPasswordHash)) {
            role = "ADMIN";
        } else if (userUsername.equals(suppliedUsername)
                && passwordEncoder.matches(suppliedPassword, userPasswordHash)) {
            role = "USER";
        }

        if (role != null) {
            String token = jwtUtil.generateToken(suppliedUsername, java.util.List.of(role));
            return ResponseEntity.ok(Map.of("token", token));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid username or password"));
    }
}
