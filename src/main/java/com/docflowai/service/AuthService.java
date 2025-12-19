package com.docflowai.service;

import com.docflowai.dto.auth.*;
import com.docflowai.exception.UnauthorizedException;
import com.docflowai.repository.User;
import com.docflowai.repository.UserRepository;
import com.docflowai.security.JwtService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepo;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public void register(RegisterRequest req) {
    String email = req.email().toLowerCase().trim();
    if (userRepo.existsByEmail(email)) {
      throw new IllegalArgumentException("Email already registered");
    }

    User u = User.builder()
        .email(email)
        .passwordHash(passwordEncoder.encode(req.password()))
        .createdAt(Instant.now())
        .build();

    userRepo.save(u);
  }

  public AuthResponse login(LoginRequest req) {
    String email = req.email().toLowerCase().trim();

    User u = userRepo.findByEmail(email)
        .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

    if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
      throw new UnauthorizedException("Invalid credentials");
    }

    return new AuthResponse(jwtService.generate(u.getId(), u.getEmail()));
  }
}
