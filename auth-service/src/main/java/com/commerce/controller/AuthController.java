package com.commerce.controller;

import com.commerce.model.AuthResponse;
import com.commerce.model.LoginRequest;
import com.commerce.model.UserResponse;
import com.commerce.service.JwtService;
import com.commerce.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final JwtService jwtService;
  private final TokenBlacklistService blacklistService;
  private final WebClient userServiceWebClient;
  private final PasswordEncoder passwordEncoder;

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    UserResponse user = userServiceWebClient
        .get()
        .uri("/by-username/" + request.username())
        .retrieve()
        .bodyToMono(UserResponse.class)
        .toFuture()
        .join();
    if (user == null || !passwordMatches(request.password(), user.password())) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }
    String token = jwtService.generateToken(user.username());
    return ResponseEntity.ok(new AuthResponse(token));
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
    String token = authHeader.substring(7);
    long ttl = jwtService.extractExpiration(token) - System.currentTimeMillis();
    if (ttl > 0) {
      blacklistService.blacklistToken(token, ttl);
    }
    return ResponseEntity.ok().build();
  }

  @GetMapping("/validate")
  public ResponseEntity<?> validate(@RequestParam String token) {
    if (blacklistService.isBlacklisted(token) || !jwtService.validateToken(token)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    return ResponseEntity.ok(jwtService.extractUsername(token));
  }

  private boolean passwordMatches(String raw, String encoded) {
    return passwordEncoder.matches(raw, encoded);
  }
}